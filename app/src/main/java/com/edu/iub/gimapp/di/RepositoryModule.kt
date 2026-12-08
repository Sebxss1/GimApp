package com.edu.iub.gimapp.di

import com.edu.iub.gimapp.data.repository.InventarioRepositoryImpl
import com.edu.iub.gimapp.data.repository.EntradaRepositoryImpl
import com.edu.iub.gimapp.data.repository.MovimientosRepositoryImpl
import com.edu.iub.gimapp.data.repository.CatalogoRepositoryImpl
import com.edu.iub.gimapp.data.repository.SesionRepositoryImpl
import com.edu.iub.gimapp.data.repository.SalidaRepositoryImpl
import com.edu.iub.gimapp.data.repository.ReportesRepositoryImpl
import com.edu.iub.gimapp.data.repository.ProveedorRepositoryImpl
import com.edu.iub.gimapp.data.repository.UsuarioRepositoryImpl
import com.edu.iub.gimapp.domain.repository.InventarioRepository
import com.edu.iub.gimapp.domain.repository.EntradaRepository
import com.edu.iub.gimapp.domain.repository.MovimientosRepository
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.SesionRepository
import com.edu.iub.gimapp.domain.repository.SalidaRepository
import com.edu.iub.gimapp.domain.repository.ReportesRepository
import com.edu.iub.gimapp.domain.repository.ProveedorRepository
import com.edu.iub.gimapp.domain.repository.UsuarioRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun sesion(implementacion: SesionRepositoryImpl): SesionRepository

    @Binds
    abstract fun inventario(implementacion: InventarioRepositoryImpl): InventarioRepository

    @Binds
    abstract fun catalogos(implementacion: CatalogoRepositoryImpl): CatalogoRepository

    @Binds
    abstract fun proveedores(implementacion: ProveedorRepositoryImpl): ProveedorRepository

    @Binds
    abstract fun entradas(implementacion: EntradaRepositoryImpl): EntradaRepository

    @Binds
    abstract fun salidas(implementacion: SalidaRepositoryImpl): SalidaRepository

    @Binds
    abstract fun movimientos(implementacion: MovimientosRepositoryImpl): MovimientosRepository

    @Binds
    abstract fun reportes(implementacion: ReportesRepositoryImpl): ReportesRepository

    @Binds
    abstract fun usuarios(implementacion: UsuarioRepositoryImpl): UsuarioRepository
}
