package com.moroccanholidays.app.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.moroccanholidays.app.R;
import com.moroccanholidays.app.data.model.Holiday;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment implements HolidayAdapter.OnHolidayClickListener {

    private MainViewModel viewModel;
    private HolidayAdapter adapter;
    private List<Holiday> allHolidays = new ArrayList<>();

    public HomeFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        RecyclerView recyclerView = view.findViewById(R.id.rv_holidays);
        EditText searchInput = view.findViewById(R.id.et_search);

        adapter = new HolidayAdapter(this);
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        viewModel.getAllHolidays().observe(getViewLifecycleOwner(), holidays -> {
            allHolidays = holidays;
            adapter.setHolidays(holidays);
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filter(String query) {
        if (query.isEmpty()) {
            adapter.setHolidays(allHolidays);
        } else {
            List<Holiday> filtered = new ArrayList<>();
            for (Holiday h : allHolidays) {
                if (h.getName().toLowerCase().contains(query.toLowerCase())) {
                    filtered.add(h);
                }
            }
            adapter.setHolidays(filtered);
        }
    }

    @Override
    public void onFavoriteClick(Holiday holiday) {
        holiday.setFavorite(!holiday.isFavorite());
        viewModel.updateHoliday(holiday);
    }
}
