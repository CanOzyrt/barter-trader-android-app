package com.group16.barter_trader;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.time.format.DateTimeParseException;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;

import com.google.android.gms.location.FusedLocationProviderClient;

import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnSuccessListener;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class ProviderSubmitGoodActivity extends AppCompatActivity {
    private String userId;
    private EditText productDetail;
    private EditText availabilityDate;
    private EditText approxValue;
    private Spinner goodCategorySpinner;
    private TextView selectedPrefCategoryTextView;
    private Button submitButton;
    private TextView dateError;

    private String selectedGoodCategory = null;
    private String selectedPrefCategories;
    private List<String> preferredExchangeCategories = new ArrayList<>();

    private FirebaseDBHelper mDbHelper;
    private FirebaseAuthHelper mAuthHelper;

    private FusedLocationProviderClient fusedLocationClient;
    private FirebaseLatLng location;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_submit_good);

        mDbHelper = ((BarterTraderApplication) getApplication()).getOrCreateDBHelper();
        mAuthHelper = ((BarterTraderApplication) getApplication()).getOrCreateAuthHelper();

        setupUserId();
        setupFields();
        setCategorySpinners();
        bindSubmit();


        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        getCurrentLocation();
    }

    private void setCategorySpinners() {
        mDbHelper.getCategoriesFromDB().addOnSuccessListener(categories -> {
            // Handle the categories here
            setupItemCategorySpinner(categories);
            setupPrefCategoriesSelector(categories);
        }).addOnFailureListener(e -> {
            // Handle any errors that occur while fetching categories
        });
    }

    private void setupItemCategorySpinner(List<String> categoryList) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(ProviderSubmitGoodActivity.this, android.R.layout.simple_spinner_item, categoryList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        goodCategorySpinner.setAdapter(adapter);
    }

    private void setupPrefCategoriesSelector(List<String> categoryList) {
        final boolean[] checkedItems = new boolean[categoryList.size()];
        Arrays.fill(checkedItems, false);
        final boolean[] initialCheckedItems = new boolean[categoryList.size()];
        final StringBuilder selectedCategoriesText = new StringBuilder();

        // Define the TextView to display selected items
        selectedPrefCategoryTextView = findViewById(R.id.selectedCategoriesTextView);

        selectedPrefCategoryTextView.setOnClickListener(view ->
            showCategorySelectionDialog(categoryList, checkedItems, initialCheckedItems, selectedCategoriesText));

        // Set the default text for the TextView
        selectedPrefCategoryTextView.setText("Select Categories");
    }

    private void showCategorySelectionDialog(List<String> categoryList, boolean[] checkedItems, boolean[] initialCheckedItems, StringBuilder selectedCategoriesText) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.multi_choice_dialog, null);
        builder.setView(dialogView);

        final ListView listView = dialogView.findViewById(R.id.multiChoiceListView);

        // Initialize checked items based on previous selections
        System.arraycopy(initialCheckedItems, 0, checkedItems, 0, checkedItems.length);

        builder.setPositiveButton("OK", (dialog, which) -> {
            // Handle the selected categories
            handleSelectedCategories(categoryList, checkedItems, selectedCategoriesText);
        });

        builder.setNegativeButton("Cancel", null);
        configureListView(categoryList, checkedItems, initialCheckedItems, listView);
        builder.create().show();
    }

    private void configureListView(List<String> categoryList, boolean[] checkedItems, boolean[] initialCheckedItems, ListView listView) {
        listView.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, categoryList));
        listView.setChoiceMode(AbsListView.CHOICE_MODE_MULTIPLE);

        // Set the checked state of items in the dialog based on the initialCheckedItems array
        for (int i = 0; i < initialCheckedItems.length; i++) {
            listView.setItemChecked(i, initialCheckedItems[i]);
        }

        listView.setOnItemClickListener((parent, view1, position, id) -> {
            checkedItems[position] = listView.isItemChecked(position);
        });
    }

    private void handleSelectedCategories(List<String> categoryList, boolean[] checkedItems, StringBuilder selectedCategoriesText) {
        selectedCategoriesText.setLength(0); // Clear the previous selections
        String item;

        for (int i = 0; i < checkedItems.length; i++) {
            if (checkedItems[i]) {
                item = categoryList.get(i);
                preferredExchangeCategories.add(item);
                if (selectedCategoriesText.length() > 0) {
                    selectedCategoriesText.append(", ");
                }
                selectedCategoriesText.append(item);
            }
        }

        // Update the TextView with the selected items or default text
        if (selectedCategoriesText.length() > 0) {
            selectedPrefCategories = selectedCategoriesText.toString();
            selectedPrefCategoryTextView.setText(selectedCategoriesText);
        } else {
            selectedPrefCategoryTextView.setText("Select Categories"); // Default text
            selectedPrefCategories = "";
        }
    }

    private void setupFields(){
        productDetail = findViewById(R.id.productDetails);
        availabilityDate = findViewById(R.id.availabilityDate);
        availabilityDate.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                clearDateError();
            }
        });

        approxValue = findViewById(R.id.approxValue);

        goodCategorySpinner = findViewById(R.id.itemCategorySpinner);
        goodCategorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                // Retrieve the selected item
                String selectedCategory = (String) parentView.getItemAtPosition(position);
                selectedGoodCategory = selectedCategory;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                // Do nothing here
            }
        });

        selectedPrefCategoryTextView = findViewById(R.id.selectedCategoriesTextView);

        dateError = findViewById(R.id.dateError);
    }

    private void setupUserId() {
        userId = mAuthHelper.getUserId();
    }


    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Request location permissions if they are not granted
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 100);
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    LatLng myLatLng = new LatLng(44.6476, -63.5728);
                    if (location != null) {
                        myLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                    }
                    ProviderSubmitGoodActivity.this.location = new FirebaseLatLng(myLatLng.latitude, myLatLng.longitude);
                });
    }

    private String getDetail(){
        return productDetail.getText().toString().trim();
    }

    private LocalDate getAvailableDate(){
        String dateString = availabilityDate.getText().toString().trim();
        try{
            return LocalDate.parse(dateString);
        } catch(DateTimeParseException e){
            showDateError();
            return null;
        }
    }

    private void showDateError(){
        dateError.setText("The date should be in format: 2023-11-01");
    }

    private FirebaseLatLng getLocation(){
        return location;
    }

    private float getApproxValue(){
        return Float.parseFloat(approxValue.getText().toString().trim());
    }

    private String getGoodCategory() { return selectedGoodCategory; }

    private List<String> getPreferredExchangeCategories() { return preferredExchangeCategories; }

    private Good getProviderGood(){
        String detail = getDetail();

        LocalDate date = getAvailableDate();
        if(date == null){
            return null;
        }

        if (location == null) { return null; }

        FirebaseLatLng place = getLocation();
        float value = getApproxValue();
        String goodCategory = getGoodCategory();
        List<String> preferredExchange = getPreferredExchangeCategories();

        String uniqueID = UUID.randomUUID().toString();

        Good good = new Good();

        good.setId(uniqueID);
        good.setDetail(detail);
        good.setAvailabilityDate(date.toString());
        good.setLocation(place);
        good.setApproxValue(value);
        good.setUserId(userId);
        good.setGoodCategory(goodCategory);
        good.setExchangePreferences(preferredExchange);
        good.setStatus("AVAILABLE");

        return good;
    }

    private void clearFields(){
        productDetail.getText().clear();
        availabilityDate.getText().clear();
        approxValue.getText().clear();
    }

    private void clearDateError(){
        dateError.setText("");
    }

    private void bindSubmit(){
        submitButton = findViewById(R.id.submitGood);
        submitButton.setOnClickListener(v -> {
            Good good = getProviderGood();
            if (good == null) {
                return;
            }

            mDbHelper.addToProvidedGoodsTable(good);
            // Registration successful
            Toast.makeText(getApplicationContext(),
                    "Good was saved successfully! Please add another good for exchange!", Toast.LENGTH_SHORT).show();
            clearFields();
        });
    }

    public void onBackButtonClicked(View view) {
        finish();
    }
}


