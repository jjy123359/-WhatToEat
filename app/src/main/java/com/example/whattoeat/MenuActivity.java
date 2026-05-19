package com.example.whattoeat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Random;

public class MenuActivity extends Activity {

    private static final String PREF_NAME = "what_to_eat_data";

    private SharedPreferences preferences;
    private String category;
    private ArrayList<String> meals;
    private ArrayAdapter<String> adapter;
    private TextView textResult;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        category = getIntent().getStringExtra("category");
        if (category == null || category.trim().length() == 0) {
            Toast.makeText(this, "未获取到餐饮类别", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView textMenuTitle = findViewById(R.id.textMenuTitle);
        textResult = findViewById(R.id.textResult);
        ListView listMeals = findViewById(R.id.listMeals);
        Button btnSuggestMeal = findViewById(R.id.btnSuggestMeal);
        Button btnAddMeal = findViewById(R.id.btnAddMeal);

        textMenuTitle.setText(category + "吃什么");
        meals = readMeals(category);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, meals);
        listMeals.setAdapter(adapter);

        btnSuggestMeal.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                suggestMeal();
            }
        });
        btnAddMeal.setOnClickListener(new android.view.View.OnClickListener() {
            @Override
            public void onClick(android.view.View v) {
                showAddMealDialog();
            }
        });

        listMeals.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, android.view.View view, int position, long id) {
                showDeleteMealDialog(position);
                return true;
            }
        });
    }

    private void suggestMeal() {
        if (meals == null || meals.size() == 0) {
            Toast.makeText(this, "当前列表为空，请先添加菜品", Toast.LENGTH_SHORT).show();
            textResult.setText("暂无可推荐菜品");
            return;
        }
        String meal = meals.get(random.nextInt(meals.size()));
        textResult.setText("推荐：" + meal);
        Toast.makeText(this, "今天就吃：" + meal, Toast.LENGTH_SHORT).show();
    }

    private void showAddMealDialog() {
        final EditText editText = new EditText(this);
        editText.setHint("请输入菜品名称");

        new AlertDialog.Builder(this)
                .setTitle("添加菜品")
                .setView(editText)
                .setNegativeButton("取消", null)
                .setPositiveButton("添加", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String meal = editText.getText().toString().trim();
                        if (!isValidText(meal)) {
                            Toast.makeText(MenuActivity.this, "菜品不能为空，也不能包含 | 或 =", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (meals.contains(meal)) {
                            Toast.makeText(MenuActivity.this, "该菜品已经存在", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        meals.add(meal);
                        saveMeals();
                        adapter.notifyDataSetChanged();
                        Toast.makeText(MenuActivity.this, "已添加菜品：" + meal, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showDeleteMealDialog(final int position) {
        final String meal = meals.get(position);
        new AlertDialog.Builder(this)
                .setTitle("删除菜品")
                .setMessage("确定删除“" + meal + "”吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        meals.remove(position);
                        saveMeals();
                        adapter.notifyDataSetChanged();
                        Toast.makeText(MenuActivity.this, "已删除菜品", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private ArrayList<String> readMeals(String category) {
        String content = preferences.getString(getMealKey(category), "");
        ArrayList<String> result = new ArrayList<>();
        if (content == null || content.trim().length() == 0) {
            return result;
        }
        String[] items = content.split("\\|");
        for (String item : items) {
            String value = item.trim();
            if (value.length() > 0) {
                result.add(value);
            }
        }
        return result;
    }

    private void saveMeals() {
        preferences.edit().putString(getMealKey(category), joinList(meals)).apply();
    }

    private boolean isValidText(String text) {
        return text != null && text.trim().length() > 0 && !text.contains("|") && !text.contains("=");
    }

    private String getMealKey(String category) {
        return "meals_" + category;
    }

    private String joinList(ArrayList<String> list) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                builder.append("|");
            }
            builder.append(list.get(i));
        }
        return builder.toString();
    }
}
