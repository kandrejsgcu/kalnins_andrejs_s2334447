package org.me.gcu.cw_currency_kalnins_andrejs_s2334447.view;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.R;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.model.CurrencyItem;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.viewmodel.ExchangeViewModel;

import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FragmentConverter extends Fragment {

    private EditText enterAmount;
    private Spinner spinnerCurrencies;
    private Button btnConvert;
    private TextView conversionResult, labelFrom, labelTo;
    private Switch switchReverse;
    private LinearLayout layoutSwap;
    private View cardFrom, cardTo, dividerLine;

    private CurrencyItem currentItem = null;

    private ExchangeViewModel viewModel;
    private List<CurrencyItem> currencyList = new ArrayList<>();

    public FragmentConverter() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(ExchangeViewModel.class);
        return inflater.inflate(R.layout.fragment_converter, container, false);
    }
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("conversionResult", conversionResult.getText().toString());
    }
    @Override
    public void onViewCreated(@NonNull View v, Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        enterAmount = v.findViewById(R.id.editAmount);
        spinnerCurrencies = v.findViewById(R.id.spinnerCurrencies);
        btnConvert = v.findViewById(R.id.btnConvert);
        conversionResult = v.findViewById(R.id.textResult);
        switchReverse = v.findViewById(R.id.switchReverse);

        layoutSwap = v.findViewById(R.id.layoutSwap);
        labelFrom = v.findViewById(R.id.labelFrom);
        labelTo = v.findViewById(R.id.labelTo);

        cardFrom = v.findViewById(R.id.cardFrom);
        cardTo = v.findViewById(R.id.cardTo);
        dividerLine = v.findViewById(R.id.dividerLine);

        refreshData();

        if (savedInstanceState != null) {
            String saved = savedInstanceState.getString("conversionResult");
            if (saved != null) {
                conversionResult.setText(saved);
                conversionResult.setTypeface(null, Typeface.BOLD);
            }
        }


        btnConvert.setOnClickListener(view -> convertAmount());
        switchReverse.setOnCheckedChangeListener((buttonView, isChecked) -> {

            layoutSwap.removeAllViews();

            if (isChecked) {

                layoutSwap.addView(labelFrom);
                layoutSwap.addView(cardTo);

                layoutSwap.addView(dividerLine);

                layoutSwap.addView(labelTo);
                layoutSwap.addView(cardFrom);

            } else {

                layoutSwap.addView(labelFrom);
                layoutSwap.addView(cardFrom);

                layoutSwap.addView(dividerLine);

                layoutSwap.addView(labelTo);
                layoutSwap.addView(cardTo);
            }

            convertAmount();
        });
    }

    private void updateCurrentItemFromSpinner() {
        if (spinnerCurrencies.getSelectedItem() == null) return;

        String selectedDisplay = (String) spinnerCurrencies.getSelectedItem();

        String selectedCode = selectedDisplay.substring(
                selectedDisplay.indexOf("(") + 1,
                selectedDisplay.indexOf(")")
        );

        for (CurrencyItem item : currencyList) {
            if (item.getTargetCode().equalsIgnoreCase(selectedCode)) {
                currentItem = item;
                break;
            }
        }
    }

    public void refreshData() {
        List<CurrencyItem> list = viewModel.getCurrencyList();
        if (list == null || list.isEmpty()) return;

        currencyList = list;

        List<String> displayList = new ArrayList<>();
        List<String> codeList = new ArrayList<>();

        for (CurrencyItem item : list) {
            displayList.add(item.getTargetName() + " (" + item.getTargetCode() + ")");
            codeList.add(item.getTargetCode());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                displayList
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCurrencies.setAdapter(adapter);

        String preSelected = viewModel.getSelectedCurrencyCode();
        if (preSelected != null) {
            int index = codeList.indexOf(preSelected);
            if (index >= 0) {
                spinnerCurrencies.setSelection(index);
            }
        }
    }
    private void convertAmount() {
        String amountStr = enterAmount.getText().toString().trim();
        String feedbackMsg;

        if (amountStr.isEmpty()) {
            feedbackMsg = "Please enter an amount.";
            updateResult(feedbackMsg);
            return;
        }

        double input;

        try {
            input = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            feedbackMsg = "Please enter an amount.";
            updateResult(feedbackMsg);
            return;
        }

        updateCurrentItemFromSpinner();

        if (currentItem == null) {
            feedbackMsg = "Please select a currency.";
            updateResult(feedbackMsg);
            return;
        }

        double rate = currentItem.getRate();
        double result;

        if (!switchReverse.isChecked()) {
            result = input * rate;
            feedbackMsg = formatAmount(input) + " GBP = " + formatAmount(result) + " " + currentItem.getTargetCode();
            updateResult(feedbackMsg);
        } else {
            result = input / rate;
            feedbackMsg = formatAmount(input) + " " + currentItem.getTargetCode() + " = " + formatAmount(result) + " GBP";
            updateResult(feedbackMsg);
        }

    }

    private String formatAmount(double value) {
        String twoDec = String.format(Locale.UK, "%.2f", value);
        if (twoDec.equals("0.00") && value != 0) {
            return String.format(Locale.UK, "%.4f", value);
        }
        return twoDec;
    }
    private void updateResult(String msg) {
        conversionResult.setText(msg);
        conversionResult.setTypeface(null, Typeface.BOLD);
    }

}