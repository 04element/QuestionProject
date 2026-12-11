package com.example.questionproject

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver


@Database(
    entities = [Question::class, Subject::class, Topic::class],
    version = 1
) // 테이블 목록에 Topic 추가
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }   // 없으면 만들어서 보관
            }

        private fun build(context: Context): AppDatabase {
            val appContext = context.applicationContext             // 앱 전체 컨텍스트
            val dbFile =
                appContext.getDatabasePath("study.db")     // 앱 전용 databases 폴더 안의 실제 파일 경로를 구한다 (ENOENT 해결 핵심)
            return Room.databaseBuilder<AppDatabase>(               // Room3 방식: 클래스는 <> 안에 적는다
                context = appContext,
                name = dbFile.absolutePath                          // 이름이 아니라 절대 경로를 넘긴다
            )
                .setDriver(BundledSQLiteDriver())                   // DB를 열 SQLite 엔진 지정
                .build()                                            // DB 생성
        }
    }
}