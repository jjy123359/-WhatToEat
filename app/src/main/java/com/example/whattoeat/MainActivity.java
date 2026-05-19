package com.example.whattoeat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class MainActivity extends Activity {

    private static final String PREF_NAME = "what_to_eat_data";
    private static final String KEY_INITIALIZED = "initialized";
    private static final String KEY_CATEGORIES = "categories";

    private SharedPreferences preferences;
    private ArrayList<String> categories;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        initDefaultDataIfNeeded();

        categories = readList(KEY_CATEGORIES);
        ListView listCategories = findViewById(R.id.listCategories);
        Button btnAddCategory = findViewById(R.id.btnAddCategory);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, categories);
        listCategories.setAdapter(adapter);

        listCategories.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(MainActivity.this, MenuActivity.class);
                intent.putExtra("category", categories.get(position));
                startActivity(intent);
            }
        });

        listCategories.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                showDeleteCategoryDialog(position);
                return true;
            }
        });

        btnAddCategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddCategoryDialog();
            }
        });
    }

    private void initDefaultDataIfNeeded() {
        if (preferences.getBoolean(KEY_INITIALIZED, false)) {
            return;
        }

        ArrayList<String> defaultCategories = new ArrayList<>();
        SharedPreferences.Editor editor = preferences.edit();

        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(getAssets().open("foods.txt"), "UTF-8")
            );
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.length() == 0 || !line.contains("=")) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                String category = parts[0].trim();
                String meals = parts[1].trim();
                if (category.length() > 0 && meals.length() > 0) {
                    defaultCategories.add(category);
                    editor.putString(getMealKey(category), meals);
                }
            }
            reader.close();
        } catch (Exception e) {
            defaultCategories.add("早餐");
            defaultCategories.add("午餐");
            defaultCategories.add("晚餐");
            editor.putString(getMealKey("早餐"), "豆浆油条|小笼包|鸡蛋灌饼");
            editor.putString(getMealKey("午餐"), "黄焖鸡米饭|番茄鸡蛋面|盖浇饭");
            editor.putString(getMealKey("晚餐"), "火锅|烤肉|蛋炒饭");
            Toast.makeText(this, "默认数据文件读取失败，已使用备用数据", Toast.LENGTH_SHORT).show();
        }

        editor.putString(KEY_CATEGORIES, joinList(defaultCategories));
        editor.putBoolean(KEY_INITIALIZED, true);
        editor.apply();
    }

    private void showAddCategoryDialog() {
        final EditText editText = new EditText(this);
        editText.setHint("例如：下午茶");

        new AlertDialog.Builder(this)
                .setTitle("新增餐饮类别")
                .setView(editText)
                .setNegativeButton("取消", null)
                .setPositiveButton("添加", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String category = editText.getText().toString().trim();
                        if (!isValidText(category)) {
                            Toast.makeText(MainActivity.this, "类别不能为空，也不能包含 | 或 =", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (categories.contains(category)) {
                            Toast.makeText(MainActivity.this, "该类别已经存在", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        categories.add(category);
                        preferences.edit()
                                .putString(KEY_CATEGORIES, joinList(categories))
                                .putString(getMealKey(category), "")
                                .apply();
                        adapter.notifyDataSetChanged();
                        Toast.makeText(MainActivity.this, "已添加类别：" + category, Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showDeleteCategoryDialog(final int position) {
        final String category = categories.get(position);
        new AlertDialog.Builder(this)
                .setTitle("删除类别")
                .setMessage("确定删除“" + category + "”及其中的所有菜品吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        categories.remove(position);
                        preferences.edit()
                                .putString(KEY_CATEGORIES, joinList(categories))
                                .remove(getMealKey(category))
                                .apply();
                        adapter.notifyDataSetChanged();
                        Toast.makeText(MainActivity.this, "已删除类别", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private boolean isValidText(String text) {
        return text != null && text.trim().length() > 0 && !text.contains("|") && !text.contains("=");
    }

    private String getMealKey(String category) {
        return "meals_" + category;
    }

    private ArrayList<String> readList(String key) {
        String content = preferences.getString(key, "");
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
