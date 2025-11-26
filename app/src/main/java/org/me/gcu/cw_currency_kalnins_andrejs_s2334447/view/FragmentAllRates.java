package org.me.gcu.cw_currency_kalnins_andrejs_s2334447.view;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.R;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.model.CurrencyItem;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.viewmodel.ExchangeViewModel;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;


public class FragmentAllRates extends Fragment {

    public interface AllRatesListener {
        void onCurrencySelected(String code);
    }

    private ListView listView;
    private EditText editSearch;

    private ExchangeViewModel viewModel;
    private AllRatesListener listener;

    private List<CurrencyItem> currentList = new ArrayList<>();
    private CurrencyListAdapter adapter;

    public FragmentAllRates() {}

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof AllRatesListener) {
            listener = (AllRatesListener) context;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        viewModel = new ViewModelProvider(requireActivity()).get(ExchangeViewModel.class);
        return inflater.inflate(R.layout.fragment_all_rates, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        listView = view.findViewById(R.id.listAllRates);
        editSearch = view.findViewById(R.id.editSearch);

        refreshData();

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString().trim());
            }
        });

        listView.setOnItemClickListener((parent, v, position, id) -> {
            if (position >= 0 && position < currentList.size() && listener != null) {
                CurrencyItem clicked = currentList.get(position);
                listener.onCurrencySelected(clicked.getTargetCode());
            }
        });
    }
    public void refreshData() {

        List<CurrencyItem> list = viewModel.getCurrencyList();
        if (list == null || list.isEmpty()) return;
        updateList(list);
    }
    private void performSearch(String query) {
        List<CurrencyItem> filtered = viewModel.search(query);
        updateList(filtered);
    }
    private void updateList(List<CurrencyItem> list) {
        currentList = list;
        adapter = new CurrencyListAdapter(requireContext(), list);
        listView.setAdapter(adapter);
    }
}
