//package com.group16.barter_trader;
//
//import static org.mockito.Mockito.doAnswer;
//import static org.mockito.Mockito.when;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.mock;
//
//import androidx.recyclerview.widget.RecyclerView;
//
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.MockitoAnnotations;
//import org.mockito.junit.MockitoJUnitRunner;
//
//import com.google.firebase.database.DataSnapshot;
//import com.google.firebase.database.DatabaseError;
//import com.google.firebase.database.DatabaseReference;
//import com.google.firebase.database.FirebaseDatabase;
//import com.google.firebase.database.Query;
//import com.google.firebase.database.ValueEventListener;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@RunWith(MockitoJUnitRunner.class)
//public class SearchResultsActivityTest {
//
//    @Mock
//    FirebaseDatabase mockedFirebaseDatabase;
//    @Mock
//    DatabaseReference mockedDatabaseReference;
//    @Mock
//    Query mockedQuery;
//
//    private SearchResultsActivity searchResultsActivity;
//    private List<Good> testGoodsList;
//
//    @Before
//    public void setUp() {
//        MockitoAnnotations.initMocks(this);
//        // Prepare the SearchResultsActivity with mocked data
//        searchResultsActivity = new SearchResultsActivity();
//        searchResultsActivity.recyclerView = mock(RecyclerView.class); // Mocking the RecyclerView
//        searchResultsActivity.adapter = mock(GoodsAdapter.class); // Mocking the Adapter
//
//        // Assuming SearchResultsActivity can set a test list
//        testGoodsList = new ArrayList<>();
//        searchResultsActivity.goodsList = testGoodsList;
//
//        // Setup the mock interactions for Firebase
//        when(mockedFirebaseDatabase.getReference(anyString())).thenReturn(mockedDatabaseReference);
//        when(mockedDatabaseReference.orderByChild(anyString())).thenReturn(mockedQuery);
//    }
//
//    @Test
//    public void searchProviderGoods_WhenDataMatches_UpdatesGoodsListAndRecyclerView() {
//        // Arrange
//        String testProductName = "TestProduct";
//        when(mockedQuery.equalTo(anyString())).thenReturn(mockedQuery);
//
//        doAnswer(invocation -> {
//            ValueEventListener valueEventListener = invocation.getArgument(0);
//            DataSnapshot mockedDataSnapshot = mock(DataSnapshot.class);
//            when(mockedDataSnapshot.exists()).thenReturn(true);
//
//            DataSnapshot childSnapshot = mock(DataSnapshot.class);
//            Good testGood = new Good(); // Mocked ProviderGood
//            testGood.setDetail(testProductName);
//            when(childSnapshot.getValue(Good.class)).thenReturn(testGood);
//            when(mockedDataSnapshot.getChildren()).thenReturn(List.of(childSnapshot));
//
//            valueEventListener.onDataChange(mockedDataSnapshot);
//
//            return null;
//        }).when(mockedQuery).addListenerForSingleValueEvent(any(ValueEventListener.class));
//
//        // Act
//        searchResultsActivity.searchProviderGoods(testProductName, null, null);
//
//        // Assert
//        assert(!searchResultsActivity.goodsList.isEmpty());
//        assert(searchResultsActivity.goodsList.get(0).getDetail().equals(testProductName));
//        // Verify that notifyDataSetChanged was called to update the RecyclerView
//        Mockito.verify(searchResultsActivity.adapter).notifyDataSetChanged();
//    }
//}
//
