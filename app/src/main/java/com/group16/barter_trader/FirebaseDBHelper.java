package com.group16.barter_trader;

import android.util.Log;


import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.group16.barter_trader.user_list.IUserRepository;


import java.util.ArrayList;
import java.util.List;


import java.util.function.Consumer;
import java.util.stream.Collectors;

public class FirebaseDBHelper implements IUserRepository {

    private FirebaseDatabase mDatabase;

    private String dbUsersPath = "users";
    private String dbPreferredCategoriesPath = "preferredCategories";
    private String dbGoodsPath = "goods";

    private String dbExchangesPath = "exchanges";

    public FirebaseDBHelper(String firebaseURL) {
        this.mDatabase = FirebaseDatabase.getInstance(firebaseURL);
    }

    public FirebaseDBHelper(FirebaseDatabase database){
        mDatabase = database;
    }

    public void addToUserTable(String userId, String name, String email) {
        DatabaseReference databaseRef = mDatabase.getReference(dbUsersPath);
        databaseRef.child(userId).child("name").setValue(name);
        databaseRef.child(userId).child("email").setValue(email);
    }

    public Task<List<String>> getCategoriesFromDB() {
        final TaskCompletionSource<List<String>> tcs = new TaskCompletionSource<>();
        DatabaseReference databaseRef = mDatabase.getReference("goodsCategories");

        databaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<String> categories = new ArrayList<>();
                for (DataSnapshot categorySnapshot : dataSnapshot.getChildren()) {
                    String category = categorySnapshot.getValue(String.class);
                    categories.add(category);
                }
                tcs.setResult(categories);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                tcs.setException(databaseError.toException());
            }
        });

        return tcs.getTask();
    }

    public Task<List<String>> getUserPreferencesFromDB(String userID) {
        final TaskCompletionSource<List<String>> tcs = new TaskCompletionSource<>();
        DatabaseReference databaseRef = mDatabase.getReference(dbUsersPath).child(userID).child(dbPreferredCategoriesPath);

        databaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<String> categories = new ArrayList<>();
                for (DataSnapshot categorySnapshot : dataSnapshot.getChildren()) {
                    String category = categorySnapshot.getValue(String.class);
                    categories.add(category);
                }

                tcs.setResult(categories);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                tcs.setException(databaseError.toException());
            }
        });

        return tcs.getTask();
    }

    public void updateUserPreferredCategories(String userId, List<String> preferredCategories) {
        DatabaseReference databaseRef = mDatabase.getReference(dbUsersPath).child(userId);

        databaseRef.child(dbPreferredCategoriesPath).removeValue();
        databaseRef.child(dbPreferredCategoriesPath).setValue(preferredCategories);
    }

    public void addToProvidedGoodsTable(Good good) {
        DatabaseReference databaseRef = mDatabase.getReference(dbGoodsPath);
        String goodId = good.getId();
        String details = good.getDetail();
        List<String> exchangePreferences = good.getExchangePreferences();
        databaseRef.child(goodId).child("detail").setValue(details, (databaseError, databaseReference) -> {
            if (databaseError != null) {
                Log.w("FirebaseError", "Data could not be saved: " + databaseError.getMessage());
            } else {
                Log.d("FirebaseSuccess", "Data saved successfully.");
            }
        });
        databaseRef.child(goodId).child("location").setValue(good.getLocation());
        databaseRef.child(goodId).child("availabilityDate").setValue(good.getAvailabilityDate());
        databaseRef.child(goodId).child("approxValue").setValue(good.getApproxValue());
        databaseRef.child(goodId).child("userId").setValue(good.getUserId());
        databaseRef.child(goodId).child("goodCategory").setValue(good.getGoodCategory());
        databaseRef.child(goodId).child("goodStatus").setValue(good.getStatus());

        if (!exchangePreferences.isEmpty()) {
            int i = 1;
            for (String category : exchangePreferences) {
                databaseRef.child(goodId).child("exchangePreferences").child(Integer.toString(i)).setValue(category);
                i++;
            }
        }
    }

    public DatabaseReference getGoods() {
        return mDatabase.getReference(dbGoodsPath);
    }

    public void getUserGoods(String userId, Consumer<List<Good>> userGoodsConsumer) {
        List<Good> userGoods = new ArrayList<>();
        DatabaseReference goodsRef = mDatabase.getReference(dbGoodsPath);
        Query query = goodsRef.orderByChild("userId").equalTo(userId);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot goodSnapshot : dataSnapshot.getChildren()) {
                    Good good = goodSnapshot.getValue(Good.class);
                    good.setId(goodSnapshot.getKey());
                    good.setStatus(goodSnapshot.child("goodStatus").getValue(String.class));
                    userGoods.add(good);
                }
                userGoodsConsumer.accept(userGoods);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }


    public void getUserGoodsWithCategory(String userId, List<GoodsCategories> categories, Consumer<List<Good>> userGoodsConsumer) {
        List<String> categoryNames = categories.stream().map(category -> category.getName()).collect(Collectors.toList());
        getUserGoods(userId, allUserGoods -> {
            userGoodsConsumer.accept(allUserGoods.stream().filter(good -> categoryNames.contains(good.getGoodCategory())).collect(Collectors.toList()));
        });
    }


    public void addExchange(String userId, String providerId, Good providerGood, Good receiverGood, String providerGoodId,String receiverGoodId, String receiverId) {
        DatabaseReference exchangesRef = mDatabase.getReference("exchanges");
        String exchangeId = exchangesRef.push().getKey();
        Exchange exchange = new Exchange(providerId, providerGood, receiverGood, providerGoodId, receiverGoodId,exchangeId, receiverId);
        exchange.setProviderGood(providerGood);
        exchange.setReceiverGood(receiverGood);
        exchange.setProviderGoodId(providerGoodId);
        exchange.setReceiverGoodId(receiverGoodId);
        exchangesRef.child(exchangeId).setValue(exchange);
    }

    public void submitRating(String providerUserId, float rating) {
        Rating newRating = new Rating(providerUserId, rating);

        // Save the rating to the database
        DatabaseReference ratingsRef = FirebaseDatabase.getInstance().getReference("ratings");
        ratingsRef.child(providerUserId).push().setValue(newRating);

        // After submitting a rating, update the provider's average rating
        updateProviderRating(providerUserId, rating);
    }

    public Task<Float> getProviderAverageRating(String providerUserId) {
        TaskCompletionSource<Float> tcs = new TaskCompletionSource<>();

        DatabaseReference ratingsRef = mDatabase.getReference("provider_ratings").child(providerUserId);

        ratingsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                float totalRating = 0;
                int ratingCount = 0;

                for (DataSnapshot ratingSnapshot : dataSnapshot.getChildren()) {
                    Rating rating = ratingSnapshot.getValue(Rating.class);
                    totalRating += rating.getRating();
                    ratingCount++;
                }

                float averageRating = (ratingCount > 0) ? (totalRating / ratingCount) : 0;
                tcs.setResult(averageRating);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                tcs.setException(databaseError.toException());
            }
        });

        return tcs.getTask();
    }


    public void getUser(String id, Consumer<User> consumer){
        DatabaseReference userRef = mDatabase.getReference("users/" + id);
        userRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                user.setId(snapshot.getKey());
                consumer.accept(user);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    @Override
    public void getAllUsers(Consumer<List<User>> consumer) {
        List<User> users = new ArrayList<>();
        DatabaseReference usersRef = mDatabase.getReference("users");
        usersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                    User user = userSnapshot.getValue(User.class);
                    user.setId(userSnapshot.getKey());
                    users.add(user);
                }
                consumer.accept(users);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("FirebaseDBHelper", "Database error: " + databaseError.getMessage());
            }
        });
    }


    public void checkUserHasPostedGoods(String userId, Consumer<Boolean> hasPostedGoodsCallback) {
        DatabaseReference goodsRef = mDatabase.getReference(dbGoodsPath);
        Query query = goodsRef.orderByChild("userId").equalTo(userId);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                boolean hasPostedGoods = dataSnapshot.exists() && dataSnapshot.hasChildren();
                hasPostedGoodsCallback.accept(hasPostedGoods);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.w("FirebaseDBHelper", "checkUserHasPostedGoods:onCancelled", databaseError.toException());
                hasPostedGoodsCallback.accept(false);
            }
        });
    }

    public DatabaseReference getExchanges() {
        return mDatabase.getReference("exchanges");
    }


    public void updateGoodStatus(String goodId, String newStatus) {
        DatabaseReference goodRef = mDatabase.getReference(dbGoodsPath).child(goodId).child("goodStatus");
        goodRef.setValue(newStatus);
    }

    public void updateExchangeStatus(String exchangeId, String newStatus) {
        DatabaseReference goodRef = mDatabase.getReference(dbExchangesPath).child(exchangeId).child("status");
        goodRef.setValue(newStatus);
    }


    public void checkUserHasExchanges(String userId, Consumer<Boolean> callback) {
        DatabaseReference exchangesRef = mDatabase.getReference("exchanges");
        Query query = exchangesRef.orderByChild("providerId").equalTo(userId);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                callback.accept(dataSnapshot.exists());

                // Handle possible errors.
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("FirebaseDBHelper", "Database error: " + databaseError.getMessage());
                callback.accept(false);
            }
        });
    }
    public void getTotalReceivedValue(String userId, Consumer<Float> receievedValueConsumer){
        getValueReceivedAsReceiver(userId, asReceiver -> {
            getValueReceivedAsProvider(userId, asProvider -> {
                receievedValueConsumer.accept(asProvider + asReceiver);
            });
        });
    }

    public void getTotalNumberOfReceivedItems(String userId, Consumer<Integer> consumer){
        getReceivedGoodsAsReceiver(userId, goods1 -> {
            getReceivedGoodsAsProvider(userId, goods2 -> {
                consumer.accept(goods1.size()+goods2.size());
            });
        });
    }

    private void getValueReceivedAsReceiver(String userId, Consumer<Float> receievedValueConsumer){
        getReceivedGoodsAsReceiver(userId, goods -> {
            float sum = 0;
            for(Good good: goods){
                sum += good.getApproxValue();
            }
            receievedValueConsumer.accept(sum);
        });
    }

    private void getValueReceivedAsProvider(String userId, Consumer<Float> receievedValueConsumer){
        getReceivedGoodsAsProvider(userId, goods -> {
            float sum = 0;
            for(Good good: goods){
                sum += good.getApproxValue();
            }
            receievedValueConsumer.accept(sum);
        });
    }

    public void getAllExchangesAsProvider(String userId, Consumer<List<Exchange>> exchangeListConsumer){
        Query q = mDatabase.getReference("exchanges").orderByChild("providerId").equalTo(userId);
        q.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Exchange> exchangeList = new ArrayList<>();
                for(DataSnapshot exchangeSnapshot: snapshot.getChildren()){
                    Exchange exchange = exchangeSnapshot.getValue(Exchange.class);
                    exchangeList.add(exchange);
                }
                exchangeListConsumer.accept(exchangeList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    public void getAllExchangesAsReceiver(String userId, Consumer<List<Exchange>> exchangeListConsumer){
        Query q = mDatabase.getReference("exchanges").orderByChild("receiverId").equalTo(userId);
        q.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Exchange> exchangeList = new ArrayList<>();
                for(DataSnapshot exchangeSnapshot: snapshot.getChildren()){
                    Exchange exchange = exchangeSnapshot.getValue(Exchange.class);
                    exchangeList.add(exchange);
                }
                exchangeListConsumer.accept(exchangeList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void getReceivedGoodsAsProvider(String userId, Consumer<List<Good>> goodListConsumer){
        getAllExchangesAsProvider(userId, exchanges -> {
            List<Good> goodList = new ArrayList<>();
            for(Exchange exchange: exchanges){
                if(exchange.isDone()){
                    goodList.add(exchange.getReceiverGood());
                }
            }
            goodListConsumer.accept(goodList);
        });
    }

    void getReceivedGoodsAsReceiver(String userId, Consumer<List<Good>> goodListConsumer){
        getAllExchangesAsReceiver(userId, exchanges -> {
            List<Good> goodList = new ArrayList<>();
            for(Exchange exchange: exchanges){
                if(exchange.isDone()){
                    goodList.add(exchange.getProviderGood());
                }
            }
            goodListConsumer.accept(goodList);
        });
    }

    public void getAvailableGoodByUser(String userId, Consumer<List<Good>> countConsumer){
        getUserGoods(userId, goods ->{
            List<Good> goodList = new ArrayList<>();
            for(Good good: goods){
                if(good.isAvailable()){
                    goodList.add(good);
                }
            }
            countConsumer.accept(goodList);
        });
    }


    public void updateProviderRating(String providerId, float rating) {
        DatabaseReference ratingsRef = mDatabase.getReference("provider_ratings");
        String ratingId = ratingsRef.child(providerId).push().getKey();

        Rating ratingObject = new Rating(providerId, rating);

        // Store the rating under a unique ID
        ratingsRef.child(providerId).child(ratingId).setValue(ratingObject);
    }


}
