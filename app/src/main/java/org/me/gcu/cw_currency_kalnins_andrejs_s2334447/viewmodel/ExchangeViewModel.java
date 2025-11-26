package org.me.gcu.cw_currency_kalnins_andrejs_s2334447.viewmodel;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.util.CurrencyAliasesMap;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.model.CurrencyItem;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.model.CurrencyFetcher;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.model.CurrencyFeed;

import androidx.lifecycle.ViewModel;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class ExchangeViewModel extends ViewModel {

    private CurrencyFeed currencyFeed = new CurrencyFeed();
    private CurrencyFetcher fetcher = new CurrencyFetcher();
    private String selectedCurrencyCode = null;
    private Handler uiHandler = new Handler(Looper.getMainLooper());
    private final HashMap<String, List<String>> currencyAliases = CurrencyAliasesMap.getAliases();
    private CurrencyCallback callback;
    private final long UPDATE_INTERVAL = 60 * 60 * 1000;

    public interface CurrencyCallback {
        void onDataUpdated(boolean fromNetwork);
        void onError(String message);
    }

    public void setCallback(CurrencyCallback callback) {
        this.callback = callback;
    }
    public List<CurrencyItem> getCurrencyList() {
        return currencyFeed.getItems();
    }
    public String getFeedTitle() {
        return currencyFeed.getFeedTitle();
    }

    public String getFeedLastBuildDate() {
        return currencyFeed.getFeedLastBuildDate();
    }

    public CurrencyFeed getCurrencyFeed() {
        return currencyFeed;
    }
    private final Runnable autoUpdateRunnable = new Runnable() {
        @Override
        public void run() {
            fetchData("https://www.fx-exchange.com/gbp/rss.xml");
            uiHandler.postDelayed(this, UPDATE_INTERVAL);
        }
    };
    public void startAutoUpdate() {
        uiHandler.postDelayed(autoUpdateRunnable, UPDATE_INTERVAL);
    }
    public void stopAutoUpdate() {
        uiHandler.removeCallbacks(autoUpdateRunnable);
    }
    public void fetchData(String url) {
        new Thread(() -> {
            try {
                CurrencyFeed fetched = fetcher.fetchCurrencyData(url);

                currencyFeed = fetched;

                uiHandler.post(() -> {
                    if (callback != null) {
                        callback.onDataUpdated(true);
                    }
                });

            } catch (Exception e) {
                Log.e("ExchangeViewModel", "Error in fetchData: " + e);

                uiHandler.post(() -> {
                    if (callback != null) {
                        callback.onError("Unable to load the exchange rate data. Please check your internet connection and retry.");
                    }
                });
            }
        }).start();
    }

    public void loadDataIfNeeded(){
        if(!hasData()){
            fetchData("https://www.fx-exchange.com/gbp/rss.xml");
        }else if (callback != null){
            callback.onDataUpdated(false);
        }
    }
    public List<CurrencyItem> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>(currencyFeed.getItems());
        }
        String finalQuery = query.toLowerCase();

        return currencyFeed.getItems().stream()
                .filter(item -> isMatch(item, finalQuery))
                .collect(Collectors.toList());
    }
    private boolean isMatch(CurrencyItem item, String query) {

        if (item.getTargetName().toLowerCase().contains(query)) return true;
        if (item.getTargetCode().toLowerCase().contains(query)) return true;

        List<String> aliasList = currencyAliases.get(item.getTargetCode());
        if (aliasList != null) {
            for (String alias : aliasList) {
                if (alias.contains(query)) return true;
            }
        }

        return false;
    }
    public boolean hasData() {
        return currencyFeed != null
                && currencyFeed.getItems() != null
                && !currencyFeed.getItems().isEmpty();
    }
    public void setSelectedCurrencyCode(String code) {
        this.selectedCurrencyCode = code;
    }
    public String getSelectedCurrencyCode() {
        return selectedCurrencyCode;
    }

}

