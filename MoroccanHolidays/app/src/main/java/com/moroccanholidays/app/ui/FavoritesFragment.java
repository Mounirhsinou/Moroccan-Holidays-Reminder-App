package com.moroccanholidays.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.moroccanholidays.app.R;
import com.moroccanholidays.app.data.model.Holiday;

public class FavoritesFragment extends Fragment implements HolidayAdapter.OnHolidayClickListener {

    private MainViewModel viewModel;
    private HolidayAdapter adapter;
    private View emptyState;

    public FavoritesFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        RecyclerView recyclerView = view.findViewById(R.id.rv_favorites);
        emptyState = view.findViewById(R.id.empty_state);

        adapter = new HolidayAdapter(this);
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        viewModel.getFavoriteHolidays().observe(getViewLifecycleOwner(), holidays -> {
            adapter.setHolidays(holidays);
            if (holidays.isEmpty()) {
                emptyState.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                emptyState.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onFavoriteClick(Holiday holiday) {
        holiday.setFavorite(!holiday.isFavorite());
        viewModel.updateHoliday(holiday);
    }
}
