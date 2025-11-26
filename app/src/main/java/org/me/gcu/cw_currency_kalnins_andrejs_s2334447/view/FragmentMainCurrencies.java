package org.me.gcu.cw_currency_kalnins_andrejs_s2334447.view;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.cardview.widget.CardView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.R;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.model.CurrencyItem;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.viewmodel.ExchangeViewModel;

import java.util.List;

public class FragmentMainCurrencies extends Fragment {

    public interface MainCurrenciesListener {
        void onMainCurrencySelected(String code);
    }


    private CardView cardUsd, cardEur, cardJpy;
    private TextView textUsdRate, textEurRate, textJpyRate;
    private TextView feedLastUpdated;

    private ExchangeViewModel viewModel;
    private MainCurrenciesListener listener;

    public FragmentMainCurrencies() { }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof MainCurrenciesListener) {
            listener = (MainCurrenciesListener) context;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(ExchangeViewModel.class);

        View v = inflater.inflate(R.layout.fragment_main_currencies, container, false);

        cardUsd = v.findViewById(R.id.cardUsd);
        cardEur = v.findViewById(R.id.cardEur);
        cardJpy = v.findViewById(R.id.cardJpy);

        textUsdRate = v.findViewById(R.id.textUsdRate);
        textEurRate = v.findViewById(R.id.textEurRate);
        textJpyRate = v.findViewById(R.id.textJpyRate);
        feedLastUpdated = v.findViewById(R.id.txtUpdated);

        cardUsd.setOnClickListener(view -> {
            if (listener != null) listener.onMainCurrencySelected("USD");
        });
        cardEur.setOnClickListener(view -> {
            if (listener != null) listener.onMainCurrencySelected("EUR");
        });
        cardJpy.setOnClickListener(view -> {
            if (listener != null) listener.onMainCurrencySelected("JPY");
        });

        return v;
    }

    @Override
    public void onViewCreated(@NonNull View v, Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        refreshData();
    }

    public void refreshData() {
        if (viewModel == null) return;
        List<CurrencyItem> list = viewModel.getCurrencyList();
        if (list == null || list.isEmpty()) return;

        setRate("USD", textUsdRate, list);
        setRate("EUR", textEurRate, list);
        setRate("JPY", textJpyRate, list);

        feedLastUpdated.setText("Rates last updated: " + viewModel.getFeedLastBuildDate());
    }

    private void setRate(String code, TextView tv, List<CurrencyItem> list) {
        for (CurrencyItem item : list) {
            if (item.getTargetCode().equalsIgnoreCase(code)) {
                tv.setText(String.valueOf(item.getRate()));
                return;
            }
        }
        tv.setText("n/a");
    }
}