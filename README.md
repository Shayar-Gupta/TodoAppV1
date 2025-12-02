# Todo App (Version 1 & Version 2) – MVVM + Room + Coroutines + Fragments

This repository contains a Todo application built in **two required versions**.  
Both versions follow **Modern Android Architecture (MVVM)** with:

- Room Database  
- Coroutines  
- ViewModel + LiveData  
- Single-Activity + Multiple Fragments  
- RecyclerView with ListAdapter + DiffUtil  
- Material Components  

---

# 📌 Version Overview

## ✔ Version 1 – Basic Todo App
Version 1 implements the core functionality:

### Features
- Add/Update/Delete tasks  
- Mark tasks as completed (strike-through text)  
- Room Database with:
  - `id`
  - `title`
  - `isCompleted`
- MVVM architecture  
- Two screens using Fragments:
  - Task List
  - Add/Edit Task  
- RecyclerView with checkbox handling  
- All data stored persistently  
- Shared ViewModel so UI updates automatically  

This version demonstrates solid understanding of MVVM and Room fundamentals.

---

# ✔ Version 2 – Advanced Features & Improvements
Version 2 extends Version 1 with improved data structure, UI design, and performance tuning.

## 🔹 New Task fields added
- `subtitle: String`  
- `dateTime: Long` (timestamp storing date + time)

## 🔹 New UI additions
- Subtitle input  
- Date picker  
- Time picker  
- Modern Material card layout  
- Formatted date/time display in task list  

## 🔹 Performance improvements
- `Flow<List<Task>>` in DAO (converted to LiveData in ViewModel)  
- `ListAdapter + DiffUtil` for efficient RecyclerView updates  
- Index added on `dateTime` for faster sorting  
- Shared date formatter to avoid repeated object creation  
- `setHasFixedSize(true)` for RecyclerView optimization  
- Coroutines for all DB operations  

---

# ✔ Room Database Migration (Version 1 → Version 2 → Version 3)

Because Version 2 adds new columns (`subtitle`, `dateTime`) and an index, the database schema changed.  
To prevent data loss, a **non-destructive migration** was implemented:

```kotlin
val MIGRATION_1_3 = object : Migration(1, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE tasks ADD COLUMN subtitle TEXT NOT NULL DEFAULT ''")

        db.execSQL("ALTER TABLE tasks ADD COLUMN dateTime INTEGER NOT NULL DEFAULT 0")

        db.execSQL("CREATE INDEX IF NOT EXISTS index_tasks_dateTime ON tasks(dateTime)")
  }
}
```
