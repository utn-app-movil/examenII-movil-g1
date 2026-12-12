package cr.ac.utn.examenI.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserSessionEntity::class,
        MasterCatalogEntity::class,
        ProvinceEntity::class,
        CantonEntity::class,
        DistrictEntity::class,
        AppEntity::class,
        BidEntity::class,
        CliEntity::class,
        DashEntity::class,
        EnsEntity::class,
        EnsCompanyEntity::class,
        EnsInsuranceTypeEntity::class,
        EveEntity::class,
        ExchEntity::class,
        FliEntity::class,
        InvEntity::class,
        LibEntity::class,
        LicEntity::class,
        MarkEntity::class,
        MedEntity::class,
        NotifEntity::class,
        PayEntity::class,
        PayenEntity::class,
        PhaEntity::class,
        ProdEntity::class,
        RecruEntity::class,
        RecyEntity::class,
        RentEntity::class,
        ShipEntity::class,
        SinEntity::class,
        TrainEntity::class,
        VacEntity::class,
        VehEntity::class,
        WatEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userSessionDao(): UserSessionDao
    abstract fun masterCatalogDao(): MasterCatalogDao
    abstract fun territoryDao(): TerritoryDao

    abstract fun appDao(): AppDao
    abstract fun bidDao(): BidDao
    abstract fun cliDao(): CliDao
    abstract fun dashDao(): DashDao
    abstract fun ensDao(): EnsDao
    abstract fun ensCatalogDao(): EnsCatalogDao
    abstract fun eveDao(): EveDao
    abstract fun exchDao(): ExchDao
    abstract fun fliDao(): FliDao
    abstract fun invDao(): InvDao
    abstract fun libDao(): LibDao
    abstract fun licDao(): LicDao
    abstract fun markDao(): MarkDao
    abstract fun medDao(): MedDao
    abstract fun notifDao(): NotifDao
    abstract fun payDao(): PayDao
    abstract fun payenDao(): PayenDao
    abstract fun phaDao(): PhaDao
    abstract fun prodDao(): ProdDao
    abstract fun recruDao(): RecruDao
    abstract fun recyDao(): RecyDao
    abstract fun rentDao(): RentDao
    abstract fun shipDao(): ShipDao
    abstract fun sinDao(): SinDao
    abstract fun trainDao(): TrainDao
    abstract fun vacDao(): VacDao
    abstract fun vehDao(): VehDao
    abstract fun watDao(): WatDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tbl_empresas_aseguradoras (
                        code TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tbl_tipos_seguro (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        minPremium REAL NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "examen_database"
                )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}