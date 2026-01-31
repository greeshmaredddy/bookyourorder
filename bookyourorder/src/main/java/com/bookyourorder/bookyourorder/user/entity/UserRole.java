package com.bookyourorder.bookyourorder.user.entity;

/**
 * User roles in the BookYourOrder system
 */
public enum UserRole {
    /**
     * Super Admin - System owner/developer
     * Can: Create/manage admins, system configuration
     */
    SUPER_ADMIN("SUPER_ADMIN", "System Administrator"),
    
    /**
     * Admin - Restaurant owner/manager
     * Can: Manage restaurant, menu items, prices, orders
     */
    ADMIN("ADMIN", "Restaurant Administrator"),
    
    /**
     * Waiter - Restaurant staff member
     * Can: View orders, add notes, update order status (under admin supervision)
     */
    WAITER("WAITER", "Restaurant Waiter"),
    
    /**
     * Customer - End user
     * Can: Browse restaurants, browse menus, place orders, track status
     */
    CUSTOMER("CUSTOMER", "Customer");
    
    private final String code;
    private final String description;
    
    UserRole(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Get UserRole from code string
     */
    public static UserRole fromCode(String code) {
        for (UserRole role : values()) {
            if (role.code.equalsIgnoreCase(code)) {
                return role;
            }
        }
        return CUSTOMER; // Default role
    }
}
