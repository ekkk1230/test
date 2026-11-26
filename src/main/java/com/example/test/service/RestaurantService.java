package com.example.test.service;

import com.example.test.domain.Restaurant;
import com.example.test.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;

    public RestaurantService(
            RestaurantRepository restaurantRepository
    ) {
        this.restaurantRepository = restaurantRepository;
    }

    @Transactional
    public Restaurant recordRestaurantView(int id) {
        restaurantRepository.updateViewCount(id);

        Restaurant restaurant = restaurantRepository.findById(id);
        if (restaurant == null) {
            return null;
        }

        restaurantRepository.updateViewTable(id);

        return restaurant;
    }
}
