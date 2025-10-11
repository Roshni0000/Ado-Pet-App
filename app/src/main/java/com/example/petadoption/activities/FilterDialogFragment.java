package com.example.petadoption.activities;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.petadoption.R;

public class FilterDialogFragment extends DialogFragment {

    private EditText etBreed, etAge;
    private Spinner spGender, spCategory;
    private Button btnApply;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = new Dialog(getActivity());
        dialog.setContentView(R.layout.dialog_filter);
        dialog.setCancelable(true);

        etBreed = dialog.findViewById(R.id.et_breed);
        spGender = dialog.findViewById(R.id.sp_gender);
        spCategory = dialog.findViewById(R.id.sp_category);
        btnApply = dialog.findViewById(R.id.btn_apply);

        // Set adapters for spinners
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item, new String[]{"Any", "Male", "Female"});
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spGender.setAdapter(genderAdapter);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item, new String[]{"Any", "Dog", "Cat"});
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        btnApply.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), PetListActivity.class);
            intent.putExtra("filter_breed", etBreed.getText().toString().trim());
            intent.putExtra("filter_age", "");
            intent.putExtra("filter_gender", spGender.getSelectedItem().toString());
            intent.putExtra("filter_category", spCategory.getSelectedItem().toString());
            startActivity(intent);
            dismiss();
        });

        return dialog;
    }
}
