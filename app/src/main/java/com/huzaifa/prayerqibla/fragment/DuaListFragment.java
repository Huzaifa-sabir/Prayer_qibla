package com.huzaifa.prayerqibla.fragment;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.huzaifa.prayerqibla.R;
import com.huzaifa.prayerqibla.adapter.DuaAdapter;
import com.huzaifa.prayerqibla.db.PrayerDbHelper;
import com.huzaifa.prayerqibla.model.Dua;

import java.util.List;

public class DuaListFragment extends Fragment {

    private static final String ARG_CATEGORY = "ARG_CATEGORY";

    private String category = "All";
    private RecyclerView rvDuaList;
    private TextView tvEmptyState;
    private DuaAdapter adapter;
    private PrayerDbHelper dbHelper;
    private Dua selectedDuaForContextMenu;

    public DuaListFragment() {
    }

    public static DuaListFragment newInstance(String category) {
        DuaListFragment fragment = new DuaListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY, category);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            category = getArguments().getString(ARG_CATEGORY, "All");
        }
        dbHelper = PrayerDbHelper.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dua_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvDuaList = view.findViewById(R.id.rv_dua_list);
        tvEmptyState = view.findViewById(R.id.tv_empty_state);

        rvDuaList.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DuaAdapter();
        rvDuaList.setAdapter(adapter);

        registerForContextMenu(rvDuaList);

        adapter.setOnItemClickListener((dua, position) -> showDuaDetailsDialog(dua));

        adapter.setOnItemLongClickListener((dua, itemView, position) -> {
            selectedDuaForContextMenu = dua;
            requireActivity().openContextMenu(rvDuaList);
        });

        adapter.setOnPopupMenuClickListener((dua, anchorView, position) -> showPopupMenu(dua, anchorView));

        adapter.setOnBookmarkClickListener((dua, position) -> toggleBookmark(dua));

        loadDuas();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDuas();
    }

    public void loadDuas() {
        if (dbHelper == null) return;
        List<Dua> list = dbHelper.getDuasByCategory(category);
        if (list.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvDuaList.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvDuaList.setVisibility(View.VISIBLE);
            adapter.setDuas(list);
        }
    }

    private void showDuaDetailsDialog(Dua dua) {
        new AlertDialog.Builder(requireContext())
                .setTitle(dua.getTitle())
                .setMessage(dua.getArabicText() + "\n\n" + dua.getTranslation())
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(Dua dua, View anchorView) {
        PopupMenu popup = new PopupMenu(requireContext(), anchorView);
        popup.getMenuInflater().inflate(R.menu.dua_popup_menu, popup.getMenu());

        popup.getMenu().findItem(R.id.popup_bookmark).setTitle(dua.isBookmarked() ? "Remove Bookmark" : "Add Bookmark");

        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.popup_bookmark) {
                toggleBookmark(dua);
                return true;
            } else if (itemId == R.id.popup_copy) {
                copyArabicToClipboard(dua);
                return true;
            } else if (itemId == R.id.popup_delete) {
                deleteDuaFromDb(dua);
                return true;
            }
            return false;
        });

        popup.show();
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        requireActivity().getMenuInflater().inflate(R.menu.dua_context_menu, menu);
        if (selectedDuaForContextMenu != null) {
            menu.setHeaderTitle(selectedDuaForContextMenu.getTitle());
            menu.findItem(R.id.context_bookmark).setTitle(selectedDuaForContextMenu.isBookmarked() ? "Remove Bookmark" : "Add Bookmark");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedDuaForContextMenu == null) return super.onContextItemSelected(item);

        int itemId = item.getItemId();
        if (itemId == R.id.context_bookmark) {
            toggleBookmark(selectedDuaForContextMenu);
            return true;
        } else if (itemId == R.id.context_share) {
            shareDua(selectedDuaForContextMenu);
            return true;
        } else if (itemId == R.id.context_delete) {
            deleteDuaFromDb(selectedDuaForContextMenu);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void toggleBookmark(Dua dua) {
        boolean newStatus = !dua.isBookmarked();
        dbHelper.updateBookmarkStatus(dua.getId(), newStatus);
        Toast.makeText(requireContext(), newStatus ? "Bookmarked!" : "Bookmark removed", Toast.LENGTH_SHORT).show();
        loadDuas();
    }

    private void copyArabicToClipboard(Dua dua) {
        ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Dua Arabic", dua.getArabicText());
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(requireContext(), "Arabic text copied to clipboard!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareDua(Dua dua) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, dua.getTitle());
        shareIntent.putExtra(Intent.EXTRA_TEXT, dua.getTitle() + "\n\n" + dua.getArabicText() + "\n\n" + dua.getTranslation());
        startActivity(Intent.createChooser(shareIntent, "Share Dua via"));
    }

    private void deleteDuaFromDb(Dua dua) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Dua")
                .setMessage("Are you sure you want to delete '" + dua.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteDua(dua.getId());
                    Toast.makeText(requireContext(), "Dua deleted", Toast.LENGTH_SHORT).show();
                    loadDuas();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}