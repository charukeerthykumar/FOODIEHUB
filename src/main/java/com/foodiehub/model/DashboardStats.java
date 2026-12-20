package com.foodiehub.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardStats implements Serializable {
    private static final long serialVersionUID = 1L;

    private int totalCustomers;
    private int totalOrders;
    private BigDecimal totalRevenue = BigDecimal.ZERO;
    private int pendingOrders;
    private int completedOrders;
    private int cancelledOrders;
    private int totalFoodItems;
    private int totalCategories;
    private Map<String, BigDecimal> dailyRevenue = new LinkedHashMap<>();
    private Map<String, Integer> statusDistribution = new LinkedHashMap<>();
    private Map<String, BigDecimal> categorySales = new LinkedHashMap<>();

    public int getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(int totalCustomers) { this.totalCustomers = totalCustomers; }

    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public int getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(int pendingOrders) { this.pendingOrders = pendingOrders; }

    public int getCompletedOrders() { return completedOrders; }
    public void setCompletedOrders(int completedOrders) { this.completedOrders = completedOrders; }

    public int getCancelledOrders() { return cancelledOrders; }
    public void setCancelledOrders(int cancelledOrders) { this.cancelledOrders = cancelledOrders; }

    public int getTotalFoodItems() { return totalFoodItems; }
    public void setTotalFoodItems(int totalFoodItems) { this.totalFoodItems = totalFoodItems; }

    public int getTotalCategories() { return totalCategories; }
    public void setTotalCategories(int totalCategories) { this.totalCategories = totalCategories; }

    public Map<String, BigDecimal> getDailyRevenue() { return dailyRevenue; }
    public void setDailyRevenue(Map<String, BigDecimal> dailyRevenue) { this.dailyRevenue = dailyRevenue; }

    public Map<String, Integer> getStatusDistribution() { return statusDistribution; }
    public void setStatusDistribution(Map<String, Integer> statusDistribution) { this.statusDistribution = statusDistribution; }

    public Map<String, BigDecimal> getCategorySales() { return categorySales; }
    public void setCategorySales(Map<String, BigDecimal> categorySales) { this.categorySales = categorySales; }
}
