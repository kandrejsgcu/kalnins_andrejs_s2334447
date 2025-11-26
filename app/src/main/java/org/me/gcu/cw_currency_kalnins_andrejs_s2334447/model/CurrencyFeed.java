package org.me.gcu.cw_currency_kalnins_andrejs_s2334447.model;

import java.util.ArrayList;
import java.util.List;
public class CurrencyFeed {
    private String feedTitle = "";
    private String feedLink = "";
    private String feedDescription = "";
    private String feedLastBuildDate = "";

    private List<CurrencyItem> items = new ArrayList<>();

    public CurrencyFeed() {
    }

    public String getFeedTitle() {
        return feedTitle;
    }

    public void setFeedTitle(String feedTitle) {
        this.feedTitle = feedTitle;
    }

    public String getFeedLink() {
        return feedLink;
    }

    public void setFeedLink(String feedLink) {
        this.feedLink = feedLink;
    }

    public String getFeedDescription() {
        return feedDescription;
    }

    public void setFeedDescription(String feedDescription) {
        this.feedDescription = feedDescription;
    }

    public String getFeedLastBuildDate() {
        return feedLastBuildDate;
    }

    public void setFeedLastBuildDate(String feedLastBuildDate) {
        this.feedLastBuildDate = feedLastBuildDate;
    }

    public List<CurrencyItem> getItems() {
        return items;
    }

    public void setItems(List<CurrencyItem> items) {
        this.items = items;
    }

    public void addItem(CurrencyItem item) {
       this.items.add(item);
    }

}
