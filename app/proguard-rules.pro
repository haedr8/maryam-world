# Room
# AGP 9: keeping a class no longer keeps its empty constructor, and Room creates the database with it
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class *
