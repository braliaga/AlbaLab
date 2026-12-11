package cl.duoc.albalab.data.remote

import cl.duoc.albalab.data.remote.dto.CambioEstadoDto
import cl.duoc.albalab.data.remote.dto.CasoExitoDto
import cl.duoc.albalab.data.remote.dto.DestinoAporteDto
import cl.duoc.albalab.data.remote.dto.FeriadoDto
import cl.duoc.albalab.data.remote.dto.IndicadorDto
import cl.duoc.albalab.data.remote.dto.LoginDto
import cl.duoc.albalab.data.remote.dto.MindicadorDto
import cl.duoc.albalab.data.remote.dto.ProductoDto
import cl.duoc.albalab.data.remote.dto.ProgramaDto
import cl.duoc.albalab.data.remote.dto.SolicitudDto
import cl.duoc.albalab.data.remote.dto.SolicitudRequestDto
import cl.duoc.albalab.data.remote.dto.SolicitudUpdateDto
import cl.duoc.albalab.data.remote.dto.TokenDto
import cl.duoc.albalab.data.remote.dto.CambioClaveDto
import cl.duoc.albalab.data.remote.dto.CambioRolDto
import cl.duoc.albalab.data.remote.dto.PerfilDto
import cl.duoc.albalab.data.remote.dto.ProductoRequestDto
import cl.duoc.albalab.data.remote.dto.RecuperarDto
import cl.duoc.albalab.data.remote.dto.RegistroUsuarioDto
import cl.duoc.albalab.data.remote.dto.RestablecerDto
import cl.duoc.albalab.data.remote.dto.UsuarioDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Microservicios propios, siempre a través del api-gateway (puerto 9090).
interface ApiAlbaLab {
    @POST("auth/login")
    suspend fun login(@Body datos: LoginDto): TokenDto

    @POST("auth/register")
    suspend fun registrar(@Body datos: RegistroUsuarioDto): UsuarioDto

    @POST("auth/recuperar")
    suspend fun recuperar(@Body datos: RecuperarDto): Response<Unit>

    @POST("auth/restablecer")
    suspend fun restablecer(@Body datos: RestablecerDto): Response<Unit>

    @GET("auth/perfil")
    suspend fun perfil(): UsuarioDto

    @PUT("auth/perfil")
    suspend fun actualizarPerfil(@Body datos: PerfilDto): UsuarioDto

    @PUT("auth/perfil/password")
    suspend fun cambiarClave(@Body datos: CambioClaveDto): Response<Unit>

    @GET("auth/usuarios")
    suspend fun usuarios(): List<UsuarioDto>

    @PATCH("auth/usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") id: Long, @Body datos: CambioRolDto): UsuarioDto

    @GET("solicitudes/mias")
    suspend fun misSolicitudes(): List<SolicitudDto>

    @POST("productos")
    suspend fun crearProducto(@Body datos: ProductoRequestDto): ProductoDto

    @PUT("productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Int, @Body datos: ProductoRequestDto): ProductoDto

    @DELETE("productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Int): Response<Unit>

    @GET("solicitudes")
    suspend fun listarSolicitudes(): List<SolicitudDto>

    @POST("solicitudes")
    suspend fun crearSolicitud(@Body datos: SolicitudRequestDto): SolicitudDto

    @PUT("solicitudes/{id}")
    suspend fun actualizarSolicitud(@Path("id") id: Int, @Body datos: SolicitudUpdateDto): SolicitudDto

    @PATCH("solicitudes/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Int, @Body datos: CambioEstadoDto): SolicitudDto

    // Response<Unit> porque el DELETE responde 204 sin cuerpo.
    @DELETE("solicitudes/{id}")
    suspend fun eliminarSolicitud(@Path("id") id: Int): Response<Unit>

    @GET("programas")
    suspend fun programas(): List<ProgramaDto>

    @GET("casos")
    suspend fun casos(): List<CasoExitoDto>

    @GET("productos")
    suspend fun productos(): List<ProductoDto>

    @GET("indicadores")
    suspend fun indicadores(): List<IndicadorDto>

    @GET("destinos")
    suspend fun destinos(): List<DestinoAporteDto>
}

// API externa 1: indicadores económicos de Chile (https://mindicador.cl/api), sin clave.
interface ApiMindicador {
    @GET("api")
    suspend fun indicadores(): MindicadorDto
}

// API externa 2: feriados de Chile (https://date.nager.at), sin clave.
interface ApiFeriados {
    @GET("api/v3/PublicHolidays/{anio}/CL")
    suspend fun feriados(@Path("anio") anio: Int): List<FeriadoDto>
}
