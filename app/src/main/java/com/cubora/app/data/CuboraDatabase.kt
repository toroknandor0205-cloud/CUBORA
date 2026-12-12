package com.cubora.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.cubora.app.data.dao.AlgorithmDao
import com.cubora.app.data.dao.SessionDao
import com.cubora.app.data.dao.SolveDao
import com.cubora.app.data.entity.AlgorithmEntity
import com.cubora.app.data.entity.AlgorithmProgressEntity
import com.cubora.app.data.entity.SessionEntity
import com.cubora.app.data.entity.SolveEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        SolveEntity::class,
        SessionEntity::class,
        AlgorithmEntity::class,
        AlgorithmProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CuboraDatabase : RoomDatabase() {
    abstract fun solveDao(): SolveDao
    abstract fun sessionDao(): SessionDao
    abstract fun algorithmDao(): AlgorithmDao

    companion object {
        @Volatile
        private var INSTANCE: CuboraDatabase? = null

        fun getInstance(context: Context): CuboraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CuboraDatabase::class.java,
                    "cubora.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    seed(database)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seed(db: CuboraDatabase) {
            // Default session
            val sessionId = db.sessionDao().insert(
                SessionEntity(name = "Session 1", isCurrent = true)
            )

            // Seed a solid set of real algorithms
            val algorithms = listOf(
                // Beginner
                AlgorithmEntity("beg_white_cross", "White Cross", "Beginner", "cross", "F R U R' U' F'", 1, "Form white cross on bottom"),
                AlgorithmEntity("beg_layer1_corners", "First Layer Corners", "Beginner", "corners", "R U R'", 1, "Insert white corners"),
                AlgorithmEntity("beg_second_layer", "Second Layer Edges", "Beginner", "edges", "U R U' R' U' F' U F", 2, "Insert middle layer edges"),
                AlgorithmEntity("beg_yellow_cross", "Yellow Cross", "Beginner", "oll", "F R U R' U' F'", 2, "Make yellow cross"),
                AlgorithmEntity("beg_oll_corners", "Orient Corners", "Beginner", "oll", "R U R' U R U2 R'", 2, "Orient last layer corners"),
                AlgorithmEntity("beg_pll_corners", "Permute Corners", "Beginner", "pll", "U R U' L' U R' U' L", 2, "Permute last layer corners"),
                AlgorithmEntity("beg_pll_edges", "Permute Edges", "Beginner", "pll", "F2 U L R' F2 L' R U F2", 2, "Permute last layer edges"),

                // 2-Look OLL
                AlgorithmEntity("oll_dot", "Dot (OLL 21)", "2-Look OLL", "oll21", "R U2 R2 F R F' U2 R' F R F'", 3, "No edges oriented"),
                AlgorithmEntity("oll_line", "Line", "2-Look OLL", "line", "F R U R' U' F'", 2, "Horizontal line"),
                AlgorithmEntity("oll_l_shape", "L-Shape", "2-Look OLL", "lshape", "F U R U' R' F'", 2, "L shape edges"),
                AlgorithmEntity("oll_sune", "Sune", "2-Look OLL", "sune", "R U R' U R U2 R'", 2, "Sune case"),
                AlgorithmEntity("oll_antisune", "Anti-Sune", "2-Look OLL", "antisune", "R U2 R' U' R U' R'", 2, "Anti-Sune"),
                AlgorithmEntity("oll_headlights", "Headlights", "2-Look OLL", "headlights", "R2 D R' U2 R D' R' U2 R'", 3, "Headlights corners"),
                AlgorithmEntity("oll_chameleon", "Chameleon", "2-Look OLL", "chameleon", "r U R' U' r' F R F'", 3, "Chameleon"),

                // 2-Look PLL
                AlgorithmEntity("pll_ua", "Ua Perm", "2-Look PLL", "ua", "R U' R U R U R U' R' U' R2", 2, "Ua permutation"),
                AlgorithmEntity("pll_ub", "Ub Perm", "2-Look PLL", "ub", "R2 U R U R' U' R' U' R' U R'", 2, "Ub permutation"),
                AlgorithmEntity("pll_h", "H Perm", "2-Look PLL", "h", "M2 U M2 U2 M2 U M2", 2, "H permutation"),
                AlgorithmEntity("pll_z", "Z Perm", "2-Look PLL", "z", "M2 U M2 U M' U2 M2 U2 M'", 3, "Z permutation"),
                AlgorithmEntity("pll_aa", "Aa Perm", "2-Look PLL", "aa", "x R' U R' D2 R U' R' D2 R2", 3, "Aa corner permutation"),
                AlgorithmEntity("pll_ab", "Ab Perm", "2-Look PLL", "ab", "x R2 D2 R U R' D2 R U' R", 3, "Ab corner permutation"),
                AlgorithmEntity("pll_e", "E Perm", "2-Look PLL", "e", "x' R U' R' D R U R' D' R U R' D R U' R' D'", 4, "E permutation"),

                // Full PLL highlights
                AlgorithmEntity("pll_t", "T Perm", "Full PLL", "t", "R U R' U' R' F R2 U' R' U' R U R' F'", 3, "T permutation"),
                AlgorithmEntity("pll_j", "Ja Perm", "Full PLL", "ja", "R' U L' U2 R U' R' U2 R L", 3, "Ja permutation"),
                AlgorithmEntity("pll_y", "Y Perm", "Full PLL", "y", "F R U' R' U' R U R' F' R U R' U' R' F R F'", 4, "Y permutation"),
                AlgorithmEntity("pll_f", "F Perm", "Full PLL", "f", "R' U' F' R U R' U' R' F R2 U' R' U' R U R' U R", 4, "F permutation"),
                AlgorithmEntity("pll_v", "V Perm", "Full PLL", "v", "R' U R' U' y R' F' R2 U' R' U R' F R F", 4, "V permutation"),
                AlgorithmEntity("pll_n", "Na Perm", "Full PLL", "na", "R U R' U R U R' F' R U R' U' R' F R2 U' R' U2 R U' R'", 5, "Na permutation")
            )
            db.algorithmDao().insertAll(algorithms)
        }
    }
}
