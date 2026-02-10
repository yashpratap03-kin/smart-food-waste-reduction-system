
package com.app.smartfoodwastesystem.repository;

import com.app.smartfoodwastesystem.model.FoodItem;
import com.app.smartfoodwastesystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodRepository extends JpaRepository<FoodItem, Integer> {

    // ✅ User wise food list
    List<FoodItem> findByUser(User user);
}
