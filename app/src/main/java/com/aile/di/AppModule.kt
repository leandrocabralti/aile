package com.aile.di

import org.koin.dsl.module

val dataModule = module {
}

val domainModule = module {
}

val uiModule = module {
}

val appModule = module {
    includes(
        dataModule,
        domainModule,
        uiModule,
    )
}
