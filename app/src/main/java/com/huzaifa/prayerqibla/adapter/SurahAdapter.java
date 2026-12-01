package com.huzaifa.prayerqibla.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.huzaifa.prayerqibla.R;
import com.huzaifa.prayerqibla.model.Surah;

import java.util.ArrayList;
import java.util.List;

public class SurahAdapter extends RecyclerView.Adapter<SurahAdapter.SurahViewHolder> {

    public interface OnSurahStatusChangeListener {
        void onStatusChange(Surah surah, boolean isCompleted, int position);
    }

    private List<Surah> surahList = new ArrayList<>();
    private OnSurahStatusChangeListener statusChangeListener;

    public SurahAdapter() {
    }

    public void setSurahs(List<Surah> surahs) {
        this.surahList = surahs != null ? surahs : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnSurahStatusChangeListener(OnSurahStatusChangeListener listener) {
        this.statusChangeListener = listener;
    }

    @NonNull
    @Override
    public SurahViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_surah_card, parent, false);
        return new SurahViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SurahViewHolder holder, int position) {
        Surah surah = surahList.get(position);
        holder.bind(surah, position, statusChangeListener);
    }

    @Override
    public int getItemCount() {
        return surahList.size();
    }

    public static class SurahViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvNumber;
        private final TextView tvNameEng;
        private final TextView tvInfo;
        private final TextView tvNameAra;
        private final MaterialCheckBox cbCompleted;

        public SurahViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(R.id.tv_surah_number);
            tvNameEng = itemView.findViewById(R.id.tv_surah_name_eng);
            tvInfo = itemView.findViewById(R.id.tv_surah_info);
            tvNameAra = itemView.findViewById(R.id.tv_surah_name_ara);
            cbCompleted = itemView.findViewById(R.id.cb_surah_completed);
        }

        public void bind(Surah surah, int position, OnSurahStatusChangeListener statusChangeListener) {
            tvNumber.setText(String.valueOf(surah.getNumber()));
            tvNameEng.setText(surah.getNameEnglish());
            tvInfo.setText(surah.getType() + " • " + surah.getTotalVerses() + " Verses");
            tvNameAra.setText(surah.getNameArabic());

            cbCompleted.setOnCheckedChangeListener(null);
            cbCompleted.setChecked(surah.isCompleted());

            cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
                surah.setCompleted(isChecked);
                if (statusChangeListener != null) {
                    statusChangeListener.onStatusChange(surah, isChecked, position);
                }
            });
        }
    }
}