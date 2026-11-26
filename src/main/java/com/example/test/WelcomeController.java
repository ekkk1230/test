package com.example.test;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@Controller
public class WelcomeController {

    @GetMapping("/welcome")
    public String welcome() {
        return "greeting";
    }

    @GetMapping("/practice-page")
    public String practicePage() {
        return "practice";
    }

    @GetMapping("/menus")
    public String menus(Model model) {
        List<String> menus = List.of("menu1", "menu2");
        model.addAttribute("menuNames", menus);
        return "menus";
    }

    @GetMapping("/menus/{id}")
    public String menuDetail(
            @PathVariable("id") int id,
            Model model,
            HttpServletResponse response
    ) {
        if (id != 1) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "menu-not-found";
        }

        model.addAttribute("menuId", id);
        return "menu-detail";
    }

    @GetMapping("/books/{id}")
    public String bookDetail(
            @PathVariable(value = "id") int id,
            Model model,
            HttpServletResponse response
    ) {
        Map<Integer, String> bookMap = new HashMap<>();
        bookMap.put(1, "자바 입문");
        bookMap.put(2, "스프링 입문");

        String bookTitle = bookMap.get(id);

        if (bookTitle == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);

            // 요청한 ID가 맵에 없으면 지정한 기본 문구를 반환한다.
            bookTitle = "등록된 책이 없습니다.";
        }


        model.addAttribute("bookId", bookTitle);
        return "book-detail";
    }

    @GetMapping("/menu-form")
    public String showMenuForm() {
        return "menu-form";
    }

    @PostMapping("/menu-form")
    public String submitMenuForm(
            @RequestParam("menuName") String menuName,
            Model model
    ) {
        if (menuName.isBlank()) {
            model.addAttribute("errorMessage", "메뉴 이름을 입력해주세요.");
            model.addAttribute("draftName", menuName);
            return "menu-form";
        }

        model.addAttribute("submittedMenu", menuName);
        return "menu-form";
    }

    @GetMapping("/book-review-form")
    public String showBookReviewForm() {
        return "book-review-form";
    }

    @PostMapping("/book-review-form")
    public String submitBookReviewForm(
            @RequestParam("bookTitle") String bookTitle,
            @RequestParam("comment") String comment,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (comment.isBlank()) {
            model.addAttribute("draftBookTitle", bookTitle);
            model.addAttribute("errorMessage", "감상을 입력해주세요.");
            return "book-review-form";
        }

        model.addAttribute("bookTitle", bookTitle);
        model.addAttribute("comment", comment);
        redirectAttributes.addFlashAttribute("successMessage", "제출이 완료됐어요.");

        return "redirect:/books/1";
    }

    @GetMapping("/price-form")
    public String showPriceForm() {
        return "price-form";
    }

    @PostMapping("/price-form")
    public String submitPriceForm(
        @RequestParam("price") String price,
        Model model
    ) {
        if (price.isBlank()) {
            model.addAttribute("errorMessage", "가격을 입력해주세요.");
            return "price-form";
        }

        try {
            Double doublePrice = Double.parseDouble(price);
            String priceMessage = "변환한 가격: " + doublePrice;

            if (!Double.isFinite(doublePrice) || doublePrice < 0) {
                model.addAttribute("errorMessage", "가격은 0 이상의 유한한 숫자로 입력해주세요.");
                return "price-form";
            }
            model.addAttribute("price", priceMessage);
        } catch (NumberFormatException e) {
            model.addAttribute("errorMessage", "가격을 숫자로 입력해주세요.");
            System.out.println("숫자를 입력해주세요.");
        }

        return "price-form";
    }

    @GetMapping("/photo-practice")
    public String showPhotoPractice() {
        return "photo-practice";
    }

    @PostMapping("/photo-practice")
    public String submitPhoto(
            @RequestParam("photo") List<MultipartFile> photos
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

        return "redirect:/photo-practice";
    }
}
