package org.me.gcu.cw_currency_kalnins_andrejs_s2334447.view;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.R;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.model.CurrencyItem;
import org.me.gcu.cw_currency_kalnins_andrejs_s2334447.util.FlagMap;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import java.util.List;

public class CurrencyListAdapter extends ArrayAdapter<CurrencyItem> {

    private LayoutInflater inflater;
    private Context context;

    public CurrencyListAdapter(Context context, List<CurrencyItem> items) {
        super(context, 0, items);
        this.context = context;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.currency_list_item, parent, false);
        }

        CurrencyItem item = getItem(position);
        ImageView imgFlag = convertView.findViewById(R.id.imgFlag);
        TextView txtTitle = convertView.findViewById(R.id.txtCurrencyTitle);
        TextView txtRate = convertView.findViewById(R.id.txtRate);
        CardView cardStrength = convertView.findViewById(R.id.cardStrength);

        String code = item.getTargetCode();
        String targetCurrencyName = item.getTargetName();
        String baseCurrencyCode = item.getBaseCode();
        double conversionRate = item.getRate();

        int resId = FlagMap.getFlag(context, code);
        if (resId == 0) resId = R.drawable.default_flag;
        imgFlag.setImageResource(resId);

        txtTitle.setText(targetCurrencyName + " (" + code + ")");
        txtRate.setText("1 " + baseCurrencyCode + " = " + conversionRate + " " + code);

        double rate = item.getRate();
        int colourId;

        if (rate < 1.0) colourId = R.color.strength_weak;
        else if (rate < 5.0) colourId = R.color.strength_medium;
        else if (rate < 10.0) colourId = R.color.strength_strong;
        else colourId =  R.color.strength_excellent;

        int colour = ContextCompat.getColor(context, colourId);
        cardStrength.setCardBackgroundColor(colour);

        return convertView;
    }
}