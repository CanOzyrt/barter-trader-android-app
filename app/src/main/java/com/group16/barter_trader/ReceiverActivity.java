package com.group16.barter_trader;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AbsListView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;


import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

import com.google.android.gms.tasks.Task;
import com.group16.barter_trader.user_list.UserListActivity;

import java.util.Arrays;

public class ReceiverActivity extends AppCompatActivity implements View.OnClickListener {
    private FirebaseAuthHelper firebaseAuthHelper;
    private LinearLayout llFilterPanel;


    private TextView selectedPrefCategoryTextView;
    private List<String> preferredExchangeCategories = new ArrayList<>();
    private String selectedPrefCategories;
    private FirebaseDBHelper mDbHelper;
    private String currentUserId;

    private SearchView searchView;



    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        firebaseAuthHelper = new FirebaseAuthHelper();
        firebaseAuthHelper.redirectToLoginIfNotAuthenticated(this);

        currentUserId = firebaseAuthHelper.getCurrentUserId();

        setContentView(R.layout.receiver_page);
        setupExchangeButton();
        setupSearchButton();

        Toolbar myToolbar = (Toolbar) findViewById(R.id.receiverToolbar);

        setSupportActionBar(myToolbar);
        getSupportActionBar().setTitle("Receiver Dashboard");


        // Preferred Categories
        mDbHelper = new FirebaseDBHelper(getString(R.string.firebaseURL));
        mDbHelper.getCategoriesFromDB().addOnSuccessListener(categories -> {
            // Handle the categories here
            setupPrefCategoriesSelector(categories);
        });


        llFilterPanel = findViewById(R.id.filter_layout);

        setupStartChatButton();
    }

    @Override
    protected void onResume() {
        super.onResume();
        showReceivedValue();
    }


    public void setupSearchButton() {
        Button button = findViewById(R.id.searchItemButton);
        button.setOnClickListener(this);
    }

    public void setupExchangeButton() {
        Button button = findViewById(R.id.exchangeHistory);
        button.setOnClickListener(this);
    }

    // Method to handle rating submission by the receiver
    private void submitRating() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Submit Rating");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        builder.setView(input);

        builder.setPositiveButton("Submit", (dialog, which) -> {
            String inputRating = input.getText().toString();
            if (!inputRating.isEmpty()) {
                float rating = Float.parseFloat(inputRating);
                mDbHelper.submitRating(currentUserId, rating);
                Toast.makeText(this, "Rating submitted: " + rating, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Please enter a valid rating", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void updateProviderRating(float rating) {
        String providerUserId = "providerUserId";
        mDbHelper.updateProviderRating(providerUserId, rating);
    }

    public void exchangeHistory() {
        Intent intent = new Intent(ReceiverActivity.this, ExchangeHistoryActivity.class);
        startActivity(intent);
    }

    public void roleSwitch() {
        Toast.makeText(this, "You've switched to Provider", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(ReceiverActivity.this, ProviderActivity.class);
        startActivity(intent);
    }



        @Override
    public void onClick(View view) {
            int id = view.getId();
            if (id == R.id.exchangeHistory) {
                exchangeHistory();
            } else if (id == R.id.toggleRole) {
                roleSwitch();
            } else if (id == R.id.searchItemButton) {
                Intent intent = new Intent(ReceiverActivity.this, ListGoodsActivity.class);
                startActivity(intent);
            }
            else if (id == R.id.submitRatingButton) {
                submitRating();
            }
        }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle item selection.
        if (item.getItemId() == R.id.toggleRole) {
            roleSwitch();
            return true;
        } else if (item.getItemId() == R.id.logout) {
            firebaseAuthHelper.logout(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void displayProviderRating() {
        // Assuming you have a TextView in your layout with id providerRatingTextView
        TextView providerRatingTextView = findViewById(R.id.providerRatingTextView);

        mDbHelper.getProviderAverageRating(currentUserId).addOnSuccessListener(averageRating -> {
            // Display the average rating on the dashboard
            providerRatingTextView.setText("Rating: " + averageRating);
        });
    }



    private void setupPrefCategoriesSelector(List<String> categoryList) {
        final boolean[] checkedItems = new boolean[categoryList.size()];
        Arrays.fill(checkedItems, false);
        final boolean[] initialCheckedItems = new boolean[categoryList.size()];
        final StringBuilder selectedCategoriesText = new StringBuilder();

        // Define the TextView to display selected items
        selectedPrefCategoryTextView = findViewById(R.id.preferredCategoriesTextView);

        Task<List<String>> mycategories = mDbHelper.getUserPreferencesFromDB(currentUserId);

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
        preferredExchangeCategories.clear();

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
        // Also update the DB
        if (selectedCategoriesText.length() > 0) {
            selectedPrefCategories = selectedCategoriesText.toString();
            selectedPrefCategoryTextView.setText(selectedCategoriesText);
            mDbHelper.updateUserPreferredCategories(currentUserId, preferredExchangeCategories);
        } else {
            selectedPrefCategoryTextView.setText("Select Categories"); // Default text
            selectedPrefCategories = "";
        }
    }

    private void showReceivedValue(){
        mDbHelper.getTotalReceivedValue(firebaseAuthHelper.getCurrentUserId(), value -> {
            ((TextView) findViewById(R.id.totalRecievedValue))
                    .setText("Total received value: " + value);
        });
    }

    private void setupStartChatButton(){
        findViewById(R.id.buttonChat3).setOnClickListener(view -> {
            Intent intent = new Intent(ReceiverActivity.this, UserListActivity.class);
            startActivity(intent);
        });
    }
}