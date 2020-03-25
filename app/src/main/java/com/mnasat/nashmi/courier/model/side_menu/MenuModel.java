package com.mnasat.nashmi.courier.model.side_menu;



public class MenuModel {

    private String itemName;
    private String itemWallet;
    private int itemIcon;
    private boolean isSelected;

    public MenuModel(String itemName, int itemIcon, String itemWallet) {
        this.itemName = itemName;
        this.itemIcon = itemIcon;
        this.itemWallet = itemWallet;
    }

    public MenuModel() {
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public String getItemWallet() {
        return itemWallet;
    }

    public void setItemWallet(String itemWallet) {
        this.itemWallet = itemWallet;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getItemIcon() {
        return itemIcon;
    }

    public void setItemIcon(int itemIcon) {
        this.itemIcon = itemIcon;
    }
}
