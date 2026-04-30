package com.example.lostfound;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class AdvertAdapter extends RecyclerView.Adapter<AdvertAdapter.AdvertViewHolder> {

    Context context;
    ArrayList<Advert> advertList;

    public AdvertAdapter(Context context, ArrayList<Advert> advertList) {
        this.context = context;
        this.advertList = advertList;
    }

    @NonNull
    @Override
    public AdvertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_advert, parent, false);
        return new AdvertViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdvertViewHolder holder, int position) {
        Advert advert = advertList.get(position);

        holder.txtTitle.setText(advert.getStatus() + ": " + advert.getDescription());
        holder.txtDescription.setText("Category: " + advert.getCategory());
        holder.txtLocation.setText("Location: " + advert.getLocation());
        holder.txtTimestamp.setText("Posted: " + advert.getTimestamp());

        if (advert.getImageUri() != null && !advert.getImageUri().isEmpty()) {
            holder.imgAdvert.setImageURI(Uri.parse(advert.getImageUri()));
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, AdvertDetailActivity.class);
            intent.putExtra("advertId", advert.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return advertList.size();
    }

    public static class AdvertViewHolder extends RecyclerView.ViewHolder {

        ImageView imgAdvert;
        TextView txtTitle, txtDescription, txtLocation, txtTimestamp;

        public AdvertViewHolder(@NonNull View itemView) {
            super(itemView);

            imgAdvert = itemView.findViewById(R.id.imgAdvert);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtLocation = itemView.findViewById(R.id.txtLocation);
            txtTimestamp = itemView.findViewById(R.id.txtTimestamp);
        }
    }
}