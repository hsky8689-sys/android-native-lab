package com.example.comenzi

import com.example.comenzi.repository.AuthRepository
import com.example.comenzi.repository.HttpAuthRepository
import com.example.comenzi.repository.HttpOrdersRepository
import com.example.comenzi.repository.HttpProductsRepository
import com.example.comenzi.repository.HttpRestaurantsRepository
import com.example.comenzi.repository.OrdersRepository
import com.example.comenzi.repository.ProductsRepository
import com.example.comenzi.repository.RestaurantsRepository
import com.example.comenzi.repository.datastore.SessionRepository
import com.example.comenzi.repository.datastore.UserPreferencesRepository
import com.example.comenzi.repository.roomdatabase.DatabaseClient
import com.example.comenzi.screens.AppViewModel
import com.example.comenzi.service.Network
import com.example.comenzi.service.Notifier
import com.example.comenzi.service.PhotoReader
import com.example.comenzi.views.DropDownViewModel
import com.example.comenzi.views.EditProductViewModel
import com.example.comenzi.views.EditRestaurantViewModel
import com.example.comenzi.views.LoginViewModel
import com.example.comenzi.views.OrderHistoryView
import com.example.comenzi.views.PlaceOrdersViewModel
import com.example.comenzi.views.SearchPageView
import com.example.comenzi.views.UserSettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { SessionRepository(androidContext()) }
    single { DatabaseClient.getInstance(androidContext()).userDao() }
    single { DatabaseClient.getInstance(androidContext()).restaurantDao() }
    single { DatabaseClient.getInstance(androidContext()).productDao() }
    single { DatabaseClient.getInstance(androidContext()).orderDao() }
    single { Network(get()) }
    single { UserPreferencesRepository(get()) }

    single<OrdersRepository> { HttpOrdersRepository(get<Network>().ordersApi) }
    single<AuthRepository> { HttpAuthRepository(get<Network>().authApi) }
    single<RestaurantsRepository> { HttpRestaurantsRepository(get<Network>().restaurantsApi) }
    single<ProductsRepository> { HttpProductsRepository(get<Network>().productsApi) }
    single { PhotoReader(androidContext()) }

    single { Notifier(androidContext(), get()) }
    viewModelOf(::UserSettingsViewModel)
    viewModel{
        SearchPageView(
            get(),
            get()
        )
    }
    viewModel {
        AppViewModel(
            get(),
            get(),
            get(),
            get(),
            get()
        )
    }
    viewModel {
        LoginViewModel(get(),
                       get(),
                get(),
                             get<AppViewModel>().alwaysRemember)
    }
    viewModel { params ->
        EditRestaurantViewModel(params.get(),
                get(),
                 get(),
                get(),androidContext())
    }
    viewModel {
        PlaceOrdersViewModel(
            get(),
            get(),
            get(),
            get()
        )
    }
    viewModel { params ->
        EditProductViewModel(params.get(),
                                get(),
                          get(),
                        get()
        )
    }
    single {

    }
    viewModel{
        OrderHistoryView(
            get()
        )
    }
    viewModel{
        DropDownViewModel(
            emptyList()
        )
    }
}