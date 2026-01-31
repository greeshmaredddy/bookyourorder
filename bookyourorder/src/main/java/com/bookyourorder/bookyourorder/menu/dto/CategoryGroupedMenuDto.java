package com.bookyourorder.bookyourorder.menu.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryGroupedMenuDto {
    private String category; // "Appetizers", "Main Course", "Desserts", etc.
    private List<MenuItemDto> items;
    private Integer itemCount;
}
