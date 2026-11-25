package com.example.test.controller;

import com.example.test.repository.RestaurantRepository;
import com.example.test.Review;
import com.example.test.repository.ReviewRepository;
import com.example.test.domain.Restaurant;
import com.example.test.util.WeekDate;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Controller
public class RestaurantController {
    private final RestaurantRepository restaurantRepository;
    private final ReviewRepository reviewRepository;

    public RestaurantController(
        RestaurantRepository restaurantRepository,
        ReviewRepository reviewRepository
    ) {
        this.restaurantRepository = restaurantRepository;
        this.reviewRepository = reviewRepository;
    }

    private String notFoundFunc(Model model, HttpServletResponse response) {
        model.addAttribute("restaurantNotFound", "맛집을 찾지 못했습니다.");
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        return "restaurant-not-found";
    }

    @GetMapping("/restaurants")
    public String restaurant(
            Model model,
            @RequestParam(value = "sort", required = false) String type
    ) {
        LocalDate weekStart = WeekDate.startOfCurrentWeek();
        LocalDate weekEnd = weekStart.plusWeeks(1);

        List<RestaurantRepository.RestaurantRow> restaurants = restaurantRepository.getRestaurantList(type);
        List<RestaurantRepository.RestaurantViewRow> restaurantViewRows = restaurantRepository.getRestaurantViewList(weekStart, weekEnd);

        model.addAttribute("selectedSort", "count".equals(type) ? "count" : "date");
        model.addAttribute("restaurantRow", restaurants);
        model.addAttribute("restaurantViewRows", restaurantViewRows);
        model.addAttribute("searchCount", "전체 " + restaurants.size() + " 건");
        return "restaurants";
    }

    @GetMapping("/restaurants/search")
    public String searchRestaurant(
            @RequestParam("restaurantSearch") String restaurantSearch,
            Model model,
            @RequestParam(value = "sort", required = false) String type
    ) {
        List<RestaurantRepository.RestaurantRow> row = restaurantRepository.searchRestaurant(restaurantSearch, type);
        model.addAttribute("searchCount", row.size() + " 건");
        model.addAttribute("selectedSort", "count".equals(type) ? "count" : "date");

        if (row.isEmpty()) {
            model.addAttribute("restaurantRow", restaurantRepository.getRestaurantList(type));
            model.addAttribute("errorMessage", "검색 결과가 없습니다.");
        } else {
            model.addAttribute("restaurantRow", row);
            model.addAttribute("all", "전체보기");
        }

        return "restaurants";
    }

    @GetMapping("/restaurants/new")
    public String addRestaurant(Model model) {
        return "restaurant-form";
    }

    @GetMapping("/restaurants/{id}/edit")
    public String addRestaurant(
            @PathVariable("id") int id,
            HttpServletResponse response,
            Model model
    ) {
        Restaurant restaurant = restaurantRepository.findById(id);
        if (restaurant == null) return notFoundFunc(model, response);

        String restaurantName = restaurant.getStoreName();

        model.addAttribute("restaurantName", restaurantName);
        model.addAttribute("updateRestaurantId", id);
        return "restaurant-form";
    }

    @PostMapping("/restaurants")
    public String submitRestaurant(
            @RequestParam("name") String name,
            @RequestParam(value = "id", required = false) Integer id,
            HttpServletResponse response,
            Model model
    ) {
        if (id != null) {
            Restaurant restaurant = restaurantRepository.findById(id);
            if (restaurant == null) return notFoundFunc(model, response);

            if (name.isBlank()) {
                model.addAttribute("restaurantName", restaurant.getStoreName());
                model.addAttribute("errorMessage", "상호명을 입력해주세요.");
                model.addAttribute("updateRestaurantId", id);
                return "restaurant-form";
            }

            restaurantRepository.updateRestaurant(id, name);
        } else {
            if (name.isBlank()) {
                model.addAttribute("errorMessage", "상호명을 입력해주세요.");
                return "restaurant-form";
            }

            restaurantRepository.addRestaurant(name);
        }

        return "redirect:/restaurants";
    }

    @DeleteMapping("/restaurants/{id}/delete")
    public ResponseEntity<Void> resntaurantDelete(
            @PathVariable("id") int id
    ) {
        int deleteCount;
        try {
            deleteCount = restaurantRepository.deleteRestaurant(id);

            if (deleteCount == 0) {
                return ResponseEntity.notFound().build();
            }

        } catch (DataIntegrityViolationException e) {
            Throwable cause = e.getMostSpecificCause();
            if (cause instanceof SQLException sqlException && sqlException.getErrorCode() == 1451) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }

            throw e;
        }

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/restaurants/{id}")
    public String restaurantDetail(
            @PathVariable("id") int id,
            Model model,
            HttpServletResponse response
    ) {
        restaurantRepository.updateViewCount(id);
        Restaurant restaurant = restaurantRepository.findById(id);
        if (restaurant == null) return notFoundFunc(model, response);

        restaurantRepository.updateViewTable(id);

        model.addAttribute("id", id);
        model.addAttribute("restaurant", restaurant);

        List<Review> restaurantReviews = reviewRepository.findByRestaurant(id, restaurant);

        String averageRating;

        if (!restaurantReviews.isEmpty()) {
            double totalRating = 0.0;
            for (Review review : restaurantReviews) {
                totalRating += review.getRating();
            }
            averageRating = "후기 평균: " + String.format("%.1f", totalRating / restaurantReviews.size()) + "점";
        } else {
            averageRating = "아직 평점이 없어요.";
        }

        model.addAttribute("averageRating", averageRating);
        model.addAttribute("restaurantReviews", restaurantReviews);
        model.addAttribute("reviewCount", restaurantReviews.size());

        return "restaurant-detail";
    }

    @GetMapping("/restaurants/{id}/reviews/new")
    public String showRestaurantReview(
            @PathVariable("id") int id,
            Model model,
            HttpServletResponse response
    ) {
        Restaurant restaurant = restaurantRepository.findById(id);
        if (restaurant == null) return notFoundFunc(model, response);

        model.addAttribute("id", id);
        model.addAttribute("storeName", restaurant.getStoreName());
        return "/restaurant-review-form";
    }

    @PostMapping("/restaurants/{id}/reviews/new")
    public String submitRestaurantReview(
            @PathVariable("id") int id,
            @RequestParam("restaurantRating") String restaurantRating,
            @RequestParam("restaurantComment") String restaurantComment,
            Model model,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes
    ) {
        Restaurant restaurant = restaurantRepository.findById(id);
        if (restaurant == null) return notFoundFunc(model, response);

        model.addAttribute("id", id);
        model.addAttribute("storeName", restaurant.getStoreName());

        model.addAttribute("draftRating", restaurantRating);
        model.addAttribute("draftComment", restaurantComment);

        if (restaurantRating.isBlank()) {
            model.addAttribute("errorMessage", "평점을 입력해 주세요.");
            return "restaurant-review-form";
        }

        Double doubleRating;
        try {
            doubleRating = Double.parseDouble(restaurantRating);

            if (!Double.isFinite(doubleRating) || doubleRating < 0.0 || doubleRating > 5.0) {
                model.addAttribute("errorMessage", "0.0 이상 ~ 5.0 이하의 유효한 숫자를 입력해주세요.");
                return "restaurant-review-form";
            }
        } catch (NumberFormatException e) {
            model.addAttribute("errorMessage", "평점을 숫자로 입력해 주세요.");
            System.out.println(e.getMessage());
            return "restaurant-review-form";
        }

        if (restaurantComment.isBlank()) {
            model.addAttribute("errorMessage", "후기 내용을 입력해 주세요.");
            return "restaurant-review-form";
        }

        Review review = new Review(restaurant, restaurantComment, doubleRating);
        reviewRepository.save(id, review);

        redirectAttributes.addAttribute("id", id);
        redirectAttributes.addFlashAttribute("successMessage", "후기가 등록됐어요.");
        return "redirect:/restaurants/{id}";
    }

}