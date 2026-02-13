package com.vu.firebase_firestore.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.vu.firebase_firestore.R;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button addDataBtn = findViewById(R.id.addDataBtn);
        Button readDataBtn = findViewById(R.id.readDataBtn);
        Button updateDataBtn = findViewById(R.id.updateDataBtn);
        Button deleteDataBtn = findViewById(R.id.deleteDataBtn);

        addDataBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
              addUserData();
            }
        });
        readDataBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                 readAllData();
                getUserByEmail("vikash@gmail.com");

            }
        });
        updateDataBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateUserData();
            }
        });
    }
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    private void addUserData(){
     Map<String, Object> userData = new HashMap<>();
     userData.put("id",2);
     userData.put("first_name","Vikash");
     userData.put("last_name", "Udarsha");
     userData.put("email", "vikash@gmail.com");
     userData.put("mobile", "0701076058");

     db.collection("users") // what collection?
             .add(userData)
             .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                 @Override
                 public void onSuccess(DocumentReference documentReference) {
                     Log.d("FireStore", "Document reference id: " + documentReference.getId());
                 }
             })
             .addOnFailureListener(new OnFailureListener() {
                 @Override
                 public void onFailure(@NonNull Exception e) {
                     Log.w("FireStore", "Error adding data", e);
                 }
             });


    }
    private void readAllData(){ /// Read all ==> users collection
               db.collection("users")
                       .get()
                       .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                           @Override
                           public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                               for (QueryDocumentSnapshot snapshots : queryDocumentSnapshots){
                                   Log.d("FireStore", "Document Id: "+ snapshots.getId());
                                   Map<String, Object> data = snapshots.getData();
                               }
                           }
                       })
                       .addOnFailureListener(new OnFailureListener() {
                           @Override
                           public void onFailure(@NonNull Exception e) {
                               Log.w("FireStore", "Data loading failed", e);
                           }
                       });


    }

    private void getUserByEmail(String email){
        db.collection("users")
                .whereEqualTo("Email", email)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()){
                            for (QueryDocumentSnapshot documentSnapshot : task.getResult()){
                                Map<String, Object> data = documentSnapshot.getData();
                                Log.d("FireStore", "Name: " + data.get("first_name") + " " + data.get("last_name"));
                            }
                        }else {
                            Log.w("FireStore", "User not found");
                        }
                    }
                });

    }

    private void updateUserData(){

        db.collection("users")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()){
                            /// update
                        for (QueryDocumentSnapshot documentSnapshot : task.getResult()){
                            Map<String, Object> data = documentSnapshot.getData();

                            if (Objects.equals(data.get("id"), 2L)) {///  id == 2 (set as long value 2L)
                              documentSnapshot.getReference().update("first_name","Suraj")
                                              .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                  @Override
                                                  public void onSuccess(Void unused) {
                                                      Toast.makeText(MainActivity.this, "test", Toast.LENGTH_SHORT).show();
                                                  }
                                              })
                                                      .addOnFailureListener(new OnFailureListener() {
                                                          @Override
                                                          public void onFailure(@NonNull Exception e) {

                                                          }
                                                      });

                              break;
                            }
                            }

                        }else {
                            Log.w("FireStore", "Data loading failed");
                        }
                    }
                });

    }
}