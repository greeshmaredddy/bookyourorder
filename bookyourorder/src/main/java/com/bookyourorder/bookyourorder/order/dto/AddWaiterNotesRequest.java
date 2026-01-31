package com.bookyourorder.bookyourorder.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddWaiterNotesRequest {
    
    private String waiterNotes; // Extras/recommendations/special requests from waiter
}
