package com.example.lostandfound;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.graphics.Bitmap;
import java.util.ArrayList;
import java.util.List;

public class ItemAdapter extends BaseAdapter {
    private final Context ctx;
    private List<Item> items = new ArrayList<>();

    public ItemAdapter(Context ctx) {
        this.ctx = ctx;
    }

    public void setItems(List<Item> newItems) {
        items = newItems;
        notifyDataSetChanged();
    }

    @Override public int getCount() { return items.size(); }
    @Override public Item getItem(int position) { return items.get(position); }
    @Override public long getItemId(int position) { return items.get(position).id; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView != null ? convertView
                : LayoutInflater.from(ctx).inflate(R.layout.item_row, parent, false);

        Item item = items.get(position);
        ImageView iv = v.findViewById(R.id.ivThumb);
        TextView tvName = v.findViewById(R.id.tvName);
        TextView tvMeta = v.findViewById(R.id.tvMeta);
        TextView tvWhere = v.findViewById(R.id.tvWhere);
        TextView tvStatus = v.findViewById(R.id.tvStatus);

        Bitmap bmp = ImageUtils.load(item.imagePath, 120);
        if (bmp != null) {
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setImageBitmap(bmp);
        } else {
            iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            iv.setImageResource(R.drawable.ic_lost_found);
        }

        tvName.setText(item.name);
        tvMeta.setText(item.category);
        tvWhere.setText(item.location + "  •  " + item.date);

        if ("Returned".equals(item.status)) {
            tvStatus.setText("RETURNED");
            tvStatus.setTextColor(Color.GRAY);
        } else if ("Lost".equals(item.type)) {
            tvStatus.setText("LOST");
            tvStatus.setTextColor(Color.parseColor("#C62828"));
        } else {
            tvStatus.setText("FOUND");
            tvStatus.setTextColor(Color.parseColor("#2E7D32"));
        }
        return v;
    }
}
