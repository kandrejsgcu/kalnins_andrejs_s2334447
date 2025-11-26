/*  Starter project for Mobile Platform Development - 1st diet 25/26
    You should use this project as the starting point for your assignment.
    This project simply reads the data from the required URL and displays the
    raw data in a TextField
*/

//
// Name                 Andrejs Kalnins
// Student ID           S2334447
// Programme of Study   BSc(Hons) Software Development
//
package org.me.gcu.cw_currency_kalnins_andrejs_s2334447.view;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.R;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.viewmodel.ExchangeViewModel;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.google.android.material.navigation.NavigationBarView;


public class MainActivity extends AppCompatActivity
        implements  FragmentMainCurrencies.MainCurrenciesListener,
        FragmentAllRates.AllRatesListener {

    private ExchangeViewModel viewModel;
    private FragmentMainCurrencies fragmentMainCurrencies;
    private FragmentAllRates fragmentAllRates;
    private FragmentConverter fragmentConverter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(ExchangeViewModel.class);
        viewModel.setCallback(new ExchangeViewModel.CurrencyCallback() {

            @Override
            public void onDataUpdated(boolean fromNetwork) {
                Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);

                if (current instanceof FragmentMainCurrencies) {
                    ((FragmentMainCurrencies) current).refreshData();
                } else if (current instanceof FragmentAllRates) {
                    ((FragmentAllRates) current).refreshData();
                } else if (current instanceof FragmentConverter) {
                    ((FragmentConverter) current).refreshData();
                }
                if(fromNetwork) {
                    Toast.makeText(MainActivity.this, "Latest currency data downloaded", Toast.LENGTH_LONG).show();
                }

            }
            @Override
            public void onError(String message) {
                Log.e("ExchangeViewModel", "Error message: " + message);
                String dialogTitle;
                String dialogMessage;
                String toastText;

                if (viewModel.hasData()) {
                    dialogTitle = "Update Failed";
                    dialogMessage = "We could not update to the very latest rates.\n\nYou can continue using the rates from the last update or retry.";
                    toastText = "Offline, displaying previous rates.";
                } else {

                    dialogTitle = "No Internet Access";
                    dialogMessage = "We cannot download the currency rates.\n\nSince this is your first time loading, the app cannot function without an internet connection.\n\n" +
                            "Please check your Wi-Fi or Mobile Data connection and retry";
                    toastText = "Offline, no data available.";
                }

                Toast.makeText(MainActivity.this, toastText, Toast.LENGTH_LONG).show();

                new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle(dialogTitle)
                        .setMessage(dialogMessage)
                        .setCancelable(false)
                        .setPositiveButton("Retry", (dialog, which) -> {
                            viewModel.fetchData("https://www.fx-exchange.com/gbp/rss.xml");
                        })
                        .setNegativeButton("Close", (dialog, which) -> {
                            dialog.dismiss();
                        })
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .show();

            }
        });

        viewModel.loadDataIfNeeded();
        viewModel.startAutoUpdate();

        fragmentMainCurrencies = new FragmentMainCurrencies();
        fragmentAllRates = new FragmentAllRates();
        fragmentConverter = new FragmentConverter();

        if (savedInstanceState == null) {
            showFragment(fragmentMainCurrencies);
        }
        NavigationBarView navView = findViewById(R.id.nav_view);

        navView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_dashboard) {

                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new FragmentMainCurrencies())
                        .commit();
                return true;

            } else if (id == R.id.currency_list) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new FragmentAllRates())
                        .commit();
                return true;

            } else if (id == R.id.nav_converter) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new FragmentConverter())
                        .commit();
                return true;
            }
            return false;
        });
    }
    private void showFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragmentContainer, fragment);
        transaction.commit();
    }
    @Override
    public void onMainCurrencySelected(String code) {
        openConverter(code);
    }

    @Override
    public void onCurrencySelected(String code) {
        openConverter(code);
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        viewModel.stopAutoUpdate();
    }

    private void openConverter(String code) {
        viewModel.setSelectedCurrencyCode(code);

        NavigationBarView navView = findViewById(R.id.nav_view);
        navView.setSelectedItemId(R.id.nav_converter);

        fragmentConverter = new FragmentConverter();
        showFragment(fragmentConverter);
    }

}
