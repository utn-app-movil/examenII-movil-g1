package cr.ac.utn.examenI.data.repository

import android.content.Context
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*

object RepositoryFactory {
    private fun getDb(context: Context) = AppDatabase.getInstance(context)

    fun getAppRepository(context: Context): IBaseRepository<AppEntity> =
        AppRepository(getDb(context).appDao(), getDb(context).masterCatalogDao(), ApiClient.createService(AppApiService::class.java))

    fun getBidRepository(context: Context): IBaseRepository<BidEntity> =
        BidRepository(getDb(context).bidDao(), getDb(context).masterCatalogDao(), ApiClient.createService(BidApiService::class.java))

    fun getCliRepository(context: Context): IBaseRepository<CliEntity> =
        CliRepository(getDb(context).cliDao(), getDb(context).masterCatalogDao(), ApiClient.createService(CliApiService::class.java))

    fun getDashRepository(context: Context): IBaseRepository<DashEntity> =
        DashRepository(getDb(context).dashDao(), getDb(context).masterCatalogDao(), ApiClient.createService(DashApiService::class.java))

    fun getEnsRepository(context: Context): IBaseRepository<EnsEntity> =
        EnsRepository(getDb(context).ensDao(), getDb(context).masterCatalogDao(), ApiClient.createService(EnsApiService::class.java))

    fun getEveRepository(context: Context): IBaseRepository<EveEntity> =
        EveRepository(getDb(context).eveDao(), getDb(context).masterCatalogDao(), ApiClient.createService(EveApiService::class.java))

    fun getExchRepository(context: Context): IBaseRepository<ExchEntity> =
        ExchRepository(getDb(context).exchDao(), getDb(context).masterCatalogDao(), ApiClient.createService(ExchApiService::class.java))

    fun getFliRepository(context: Context): IBaseRepository<FliEntity> =
        FliRepository(getDb(context).fliDao(), getDb(context).masterCatalogDao(), ApiClient.createService(FliApiService::class.java))

    fun getInvRepository(context: Context): IBaseRepository<InvEntity> =
        InvRepository(getDb(context).invDao(), getDb(context).masterCatalogDao(), ApiClient.createService(InvApiService::class.java))

    fun getLibRepository(context: Context): IBaseRepository<LibEntity> =
        LibRepository(getDb(context).libDao(), getDb(context).masterCatalogDao(), ApiClient.createService(LibApiService::class.java))

    fun getLicRepository(context: Context): IBaseRepository<LicEntity> =
        LicRepository(getDb(context).licDao(), getDb(context).masterCatalogDao(), ApiClient.createService(LicApiService::class.java))

    fun getMarkRepository(context: Context): IBaseRepository<MarkEntity> =
        MarkRepository(getDb(context).markDao(), getDb(context).masterCatalogDao(), ApiClient.createService(MarkApiService::class.java))

    fun getMedRepository(context: Context): IBaseRepository<MedEntity> =
        MedRepository(getDb(context).medDao(), getDb(context).masterCatalogDao(), ApiClient.createService(MedApiService::class.java))

    fun getNotifRepository(context: Context): IBaseRepository<NotifEntity> =
        NotifRepository(
            getDb(context).notifDao(),
            getDb(context).masterCatalogDao(),
            ApiClient.createService(NotifApiService::class.java),
            getDb(context).priorityDao()
        )

    fun getPayRepository(context: Context): IBaseRepository<PayEntity> =
        PayRepository(getDb(context).payDao(), getDb(context).masterCatalogDao(), ApiClient.createService(PayApiService::class.java))

    fun getPayenRepository(context: Context): IBaseRepository<PayenEntity> =
        PayenRepository(getDb(context).payenDao(), getDb(context).masterCatalogDao(), ApiClient.createService(PayenApiService::class.java))

    fun getPhaRepository(context: Context): IBaseRepository<PhaEntity> =
        PhaRepository(getDb(context).phaDao(), getDb(context).masterCatalogDao(), ApiClient.createService(PhaApiService::class.java))

    fun getProdRepository(context: Context): IBaseRepository<ProdEntity> =
        ProdRepository(getDb(context).prodDao(), getDb(context).masterCatalogDao(), ApiClient.createService(ProdApiService::class.java))

    fun getRecruRepository(context: Context): IBaseRepository<RecruEntity> =
        RecruRepository(getDb(context).recruDao(), getDb(context).masterCatalogDao(), ApiClient.createService(RecruApiService::class.java))

    fun getRecyRepository(context: Context): IBaseRepository<RecyEntity> =
        RecyRepository(getDb(context).recyDao(), getDb(context).masterCatalogDao(), ApiClient.createService(RecyApiService::class.java))

    fun getRentRepository(context: Context): IBaseRepository<RentEntity> =
        RentRepository(getDb(context).rentDao(), getDb(context).masterCatalogDao(), ApiClient.createService(RentApiService::class.java))

    fun getShipRepository(context: Context): IBaseRepository<ShipEntity> =
        ShipRepository(getDb(context).shipDao(), getDb(context).masterCatalogDao(), ApiClient.createService(ShipApiService::class.java))

    fun getSinRepository(context: Context): IBaseRepository<SinEntity> =
        SinRepository(getDb(context).sinDao(), getDb(context).masterCatalogDao(), ApiClient.createService(SinApiService::class.java))

    fun getTrainRepository(context: Context): IBaseRepository<TrainEntity> =
        TrainRepository(getDb(context).trainDao(), getDb(context).masterCatalogDao(), ApiClient.createService(TrainApiService::class.java))

    fun getVacRepository(context: Context): IBaseRepository<VacEntity> =
        VacRepository(getDb(context).vacDao(), getDb(context).masterCatalogDao(), ApiClient.createService(VacApiService::class.java))

    fun getVehRepository(context: Context): IBaseRepository<VehEntity> =
        VehRepository(getDb(context).vehDao(), getDb(context).masterCatalogDao(), ApiClient.createService(VehApiService::class.java))

    fun getWatRepository(context: Context): IBaseRepository<WatEntity> =
        WatRepository(getDb(context).watDao(), getDb(context).masterCatalogDao(), ApiClient.createService(WatApiService::class.java))
}
