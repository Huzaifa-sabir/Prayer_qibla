package com.huzaifa.prayerqibla.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.huzaifa.prayerqibla.R;
import com.huzaifa.prayerqibla.model.Dua;

import java.util.ArrayList;
import java.util.List;

public class DuaAdapter extends RecyclerView.Adapter<DuaAdapter.DuaViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Dua dua, int position);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Dua dua, View view, int position);
    }

    public interface OnPopupMenuClickListener {
        void onPopupMenuClick(Dua dua, View anchorView, int position);
    }

    public interface OnBookmarkClickListener {
        void onBookmarkClick(Dua dua, int position);
    }

    private List<Dua> duaList = new ArrayList<>();
    private OnItemClickListener itemClickListener;
    private OnItemLongClickListener itemLongClickListener;
    private OnPopupMenuClickListener popupMenuClickListener;
    private OnBookmarkClickListener bookmarkClickListener;

    public DuaAdapter() {
    }

    public DuaAdapter(List<Dua> duaList) {
        if (duaList != null) {
            this.duaList = duaList;
        }
    }

    public void setDuas(List<Dua> newDuas) {
        this.duaList = newDuas != null ? newDuas : new ArrayList<>();
        notifyDataSetChanged();
    }

    public Dua getItem(int position) {
        if (position >= 0 && position < duaList.size()) {
            return duaList.get(position);
        }
        return null;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.itemLongClickListener = listener;
    }

    public void setOnPopupMenuClickListener(OnPopupMenuClickListener listener) {
        this.popupMenuClickListener = listener;
    }

    public void setOnBookmarkClickListener(OnBookmarkClickListener listener) {
        this.bookmarkClickListener = listener;
    }

    @NonNull
    @Override
    public DuaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dua_card, parent, false);
        return new DuaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DuaViewHolder holder, int position) {
        Dua dua = duaList.get(position);
        holder.bind(dua, position, itemClickListener, itemLongClickListener, popupMenuClickListener, bookmarkClickListener);
    }

    @Override
    public int getItemCount() {
        return duaList.size();
    }

    public static class DuaViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvCategoryChip;
        private final TextView tvTitle;
        private final TextView tvArabic;
        private final TextView tvTranslation;
        private final ImageView ivBookmark;
        private final ImageView ivPopupMenu;

        public DuaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryChip = itemView.findViewById(R.id.tv_category_chip);
            tvTitle = itemView.findViewById(R.id.tv_dua_title);
            tvArabic = itemView.findViewById(R.id.tv_arabic_text);
            tvTranslation = itemView.findViewById(R.id.tv_translation_text);
            ivBookmark = itemView.findViewById(R.id.iv_bookmark);
            ivPopupMenu = itemView.findViewById(R.id.iv_popup_menu);
        }

        public void bind(Dua dua, int position,
                         OnItemClickListener itemClickListener,
                         OnItemLongClickListener itemLongClickListener,
                         OnPopupMenuClickListener popupMenuClickListener,
                         OnBookmarkClickListener bookmarkClickListener) {
            tvCategoryChip.setText(dua.getCategory());
            tvTitle.setText(dua.getTitle());
            tvArabic.setText(dua.getArabicText());
            tvTranslation.setText(dua.getTranslation());

            ivBookmark.setImageResource(dua.isBookmarked() ? R.drawable.ic_bookmark : R.drawable.ic_bookmark_border);

            itemView.setOnClickListener(v -> {
                if (itemClickListener != null) {
                    itemClickListener.onItemClick(dua, position);
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (itemLongClickListener != null) {
                    itemLongClickListener.onItemLongClick(dua, v, position);
                    return true;
                }
                return false;
            });

            ivPopupMenu.setOnClickListener(v -> {
                if (popupMenuClickListener != null) {
                    popupMenuClickListener.onPopupMenuClick(dua, v, position);
                }
            });

            ivBookmark.setOnClickListener(v -> {
                if (bookmarkClickListener != null) {
                    bookmarkClickListener.onBookmarkClick(dua, position);
                }
            });
        }
    }
}