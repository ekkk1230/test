package com.example.test.controller;

import com.example.test.repository.RestaurantRepository;
import com.example.test.Review;
import com.example.test.repository.ReviewRepository;
import com.example.test.domain.Restaurant;
import com.example.test.service.RestaurantService;
import com.example.test.util.WeekDate;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Controller
public class RestaurantController {
    private final RestaurantRepository restaurantRepository;
    private final RestaurantService restaurantService;

    private final ReviewRepository reviewRepository;

    public RestaurantController(
        RestaurantRepository restaurantRepository,
        RestaurantService restaurantService,

        ReviewRepository reviewRepository
    ) {
        this.restaurantRepository = restaurantRepository;
        this.restaurantService = restaurantService;

        this.reviewRepository = reviewRepository;
    }

    private String notFoundFunc(Model model, HttpServletResponse response) {
        model.addAttribute("restaurantNotFound", "맛집을 찾지 못했습니다.");
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        return "restaurant-not-found";
    }

    private void savePhoto(
            List<MultipartFile> photos
    ) throws IOException {
        Path uploadDir = Path.of("uploads").toAbsolutePath();
        Files.createDirectories(uploadDir);

        for (MultipartFile file : photos) {
            if (file.isEmpty()) {
                continue;
            }

            String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
            String savedName = UUID.randomUUID() + "." + ext;

            Path destination = uploadDir.resolve(savedName);
            file.transferTo(destination);
        }
    }

    @GetMapping("/restaurants")
    public String restaurant(
            Model model,
            @RequestParam(value = "sort", required = false) String type,
            @RequestParam(value = "page", defaultValue = "1") int page
    ) {
        int pageSize = 3;
        int totalCount = restaurantRepository.countRestaurants();
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);

        int currentPage = Math.min(Math.max(1, page), Math.max(1, totalPages));
        int offset = (currentPage - 1) * pageSize;

        LocalDate weekStart = WeekDate.startOfCurrentWeek();
        LocalDate weekEnd = weekStart.plusWeeks(1);
        List<RestaurantRepository.RestaurantViewRow> restaurantViewRows = restaurantRepository.getRestaurantViewList(weekStart, weekEnd);

        List<RestaurantRepository.RestaurantRow> restaurants = restaurantRepository.getRestaurantList(type, pageSize, offset);

        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);

        model.addAttribute("selectedSort", "count".equals(type) ? "count" : "date");
        model.addAttribute("restaurantRow", restaurants);
        model.addAttribute("restaurantViewRows", restaurantViewRows);
        model.addAttribute("searchCount", "전체 " + totalCount + " 건");
        return "restaurants";
    }

    @GetMapping("/restaurants/search")
    public String searchRestaurant(
            @RequestParam("restaurantSearch") String restaurantSearch,
            Model model,
            @RequestParam(value = "sort", required = false) String type,
            @RequestParam(value = "page", defaultValue = "1") int page
    ) {
        int pageSize = 3;
        int searchCount = restaurantRepository.countRestaurantsByName(restaurantSearch);
        int totalPages = (int) Math.ceil((double) searchCount / pageSize);

        int currentPage = Math.min(Math.max(1, page), Math.max(1, totalPages));
        int offset = (currentPage - 1) * pageSize;

        List<RestaurantRepository.RestaurantRow> row = restaurantRepository.searchRestaurant(restaurantSearch, type, pageSize, offset);

        model.addAttribute("searchCount", searchCount + " 건");
        model.addAttribute("selectedSort", "count".equals(type) ? "count" : "date");
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("restaurantSearch", restaurantSearch);

        LocalDate weekStart = WeekDate.startOfCurrentWeek();
        LocalDate weekEnd = weekStart.plusWeeks(1);
        List<RestaurantRepository.RestaurantViewRow> restaurantViewRows = restaurantRepository.getRestaurantViewList(weekStart, weekEnd);

        model.addAttribute("restaurantViewRows", restaurantViewRows);
        model.addAttribute("all", "전체보기");

        if (row.isEmpty()) {
            model.addAttribute("errorMessage", "검색 결과가 없습니다.");
        } else {
            model.addAttribute("restaurantRow", row);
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
            @RequestParam(value = "photo", required = false) List<MultipartFile> photos,
            @RequestParam(value = "id", required = false) Integer id,
            HttpServletResponse response,
            Model model
    ) throws IOException {
        if (id != null) {
            Restaurant restaurant = restaurantRepository.findById(id);
            if (restaurant == null) return notFoundFunc(model, response);

            if (name.isBlank()) {
                model.addAttribute("restaurantName", restaurant.getStoreName());
                model.addAttribute("errorMessage", "상호명을 입력해주세요.");
                model.addAttribute("updateRestaurantId", id);
                return "restaurant-form";
            }

            if (photos != null && !photos.isEmpty()) savePhoto(photos);
            restaurantRepository.updateRestaurant(id, name);
        } else {
            if (name.isBlank()) {
                model.addAttribute("errorMessage", "상호명을 입력해주세요.");
                return "restaurant-form";
            }

            if (photos != null && !photos.isEmpty()) savePhoto(photos);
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

        Restaurant restaurant = restaurantService.recordRestaurantView(id);
        if (restaurant == null) return notFoundFunc(model, response);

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