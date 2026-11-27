package com.belmonte.backend.traslados.service;

import com.belmonte.backend.conductores.model.Conductor;
import com.belmonte.backend.conductores.repository.ConductorRepository;
import com.belmonte.backend.notificaciones.dto.NotificacionRequest;
import com.belmonte.backend.notificaciones.service.NotificacionService;
import com.belmonte.backend.traslados.dto.TrasladoRequest;
import com.belmonte.backend.traslados.model.Traslado;
import com.belmonte.backend.traslados.repository.TrasladoRepository;
import com.belmonte.backend.usuarios.model.Usuario;
import com.belmonte.backend.usuarios.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class TrasladoService {

    // Mismos estados que usa la app Kotlin.
    private static final String PENDIENTE = "Pendiente";
    private static final String ASIGNADO = "Asignado";
    private static final String EN_CURSO = "En Curso";
    private static final String FINALIZADO = "Finalizado";

    private final TrasladoRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final ConductorRepository conductorRepository;
    private final NotificacionService notificacionService;

    public TrasladoService(TrasladoRepository repository,
                           UsuarioRepository usuarioRepository,
                           ConductorRepository conductorRepository,
                           NotificacionService notificacionService) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.conductorRepository = conductorRepository;
        this.notificacionService = notificacionService;
    }

    @Transactional(readOnly = true)
    public List<Traslado> listar(Authentication authentication) {
        String rol = obtenerRol(authentication);
        if (rol.equals("ADMINISTRADOR")) {
            return repository.findAll();
        }
        if (rol.equals("PASAJERO")) {
            return repository.findBySolicitanteUsuarioIgnoreCase(authentication.getName());
        }
        if (rol.equals("CONDUCTOR")) {
            return repository.findAll().stream()
                    .filter(traslado -> perteneceAlConductor(traslado, authentication.getName()))
                    .toList();
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Rol sin permisos para traslados");
    }

    @Transactional(readOnly = true)
    public Traslado obtener(Long id, Authentication authentication) {
        Traslado traslado = buscarPorId(id);
        verificarLectura(traslado, authentication);
        return traslado;
    }

    @Transactional
    public Traslado crear(TrasladoRequest request, Authentication authentication) {
        String rol = obtenerRol(authentication);
        if (!rol.equals("PASAJERO") && !rol.equals("ADMINISTRADOR")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo un pasajero o administrador puede crear traslados");
        }

        if (esVacio(request.origen()) || esVacio(request.destino())
                || esVacio(request.fecha()) || esVacio(request.hora())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Origen, destino, fecha y hora son obligatorios");
        }

        Traslado entity = new Traslado();
        copiarDatos(request, entity);
        if (rol.equals("PASAJERO")) {
            entity.setSolicitanteUsuario(authentication.getName());
            entity.setConductorAsignado(null);
            entity.setEstado(PENDIENTE);
        }
        if (entity.getEstado() == null || entity.getEstado().isBlank()) {
            entity.setEstado(PENDIENTE);
        }
        return repository.save(entity);
    }

    @Transactional
    public Traslado actualizar(Long id, TrasladoRequest request, Authentication authentication) {
        Traslado entity = buscarPorId(id);
        String rol = obtenerRol(authentication);

        if (rol.equals("ADMINISTRADOR")) {
            copiarDatos(request, entity);
            return repository.save(entity);
        }

        if (rol.equals("CONDUCTOR")) {
            if (!perteneceAlConductor(entity, authentication.getName())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Este traslado no está asignado a tu usuario");
            }
            return aplicarCambioEstado(entity, request.estado());
        }

        throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "El pasajero no puede modificar un traslado");
    }

    // El administrador asigna un conductor a un traslado Pendiente (igual que en la app).
    @Transactional
    public Traslado asignar(Long id, String conductor, Authentication authentication) {
        exigirAdministrador(authentication);
        Traslado traslado = buscarPorId(id);

        if (!PENDIENTE.equalsIgnoreCase(traslado.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Solo se puede asignar un traslado en estado Pendiente");
        }
        if (esVacio(conductor)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes indicar el conductor");
        }

        String correo = conductor.trim().toLowerCase(Locale.ROOT);
        usuarioRepository.findByCorreo(correo)
                .filter(usuario -> "CONDUCTOR".equalsIgnoreCase(usuario.getRol()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El conductor indicado no existe"));

        if (hayConflicto(traslado.getId(), correo, traslado.getFecha(), traslado.getHora())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El conductor ya tiene un traslado asignado o en curso en esa fecha y hora");
        }

        traslado.setConductorAsignado(correo);
        traslado.setEstado(ASIGNADO);
        Traslado guardado = repository.save(traslado);

        notificar(guardado.getSolicitanteUsuario(), "Traslado asignado",
                "Tu traslado #" + guardado.getId() + " ya tiene conductor asignado");
        notificar(correo, "Nuevo traslado",
                "Se te asignó el traslado #" + guardado.getId());
        return guardado;
    }

    // El pasajero dueño de la solicitud (o el administrador) cambia la fecha y la hora
    // mientras el traslado esté Pendiente o Asignado.
    @Transactional
    public Traslado modificarHorario(Long id, String fecha, String hora, Authentication authentication) {
        Traslado traslado = buscarPorId(id);
        String rol = obtenerRol(authentication);

        boolean esDuenio = rol.equals("PASAJERO")
                && esMismoCorreo(traslado.getSolicitanteUsuario(), authentication.getName());
        if (!esDuenio && !rol.equals("ADMINISTRADOR")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el pasajero que hizo la solicitud o el administrador pueden cambiar el horario");
        }
        if (!PENDIENTE.equalsIgnoreCase(traslado.getEstado())
                && !ASIGNADO.equalsIgnoreCase(traslado.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Solo se puede cambiar el horario de un traslado Pendiente o Asignado");
        }
        if (esVacio(fecha) || esVacio(hora)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha y la hora son obligatorias");
        }

        String conductor = traslado.getConductorAsignado();
        if (!esVacio(conductor) && hayConflicto(traslado.getId(), conductor, fecha, hora)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El conductor asignado ya tiene otro traslado en esa fecha y hora");
        }

        traslado.setFecha(fecha.trim());
        traslado.setHora(hora.trim());
        Traslado guardado = repository.save(traslado);

        String aviso = "El traslado #" + guardado.getId() + " ahora es el "
                + guardado.getFecha() + " a las " + guardado.getHora();
        notificar(conductor, "Horario modificado", aviso);
        if (rol.equals("ADMINISTRADOR")) {
            notificar(guardado.getSolicitanteUsuario(), "Horario modificado", aviso);
        }
        return guardado;
    }

    // El conductor asignado inicia o finaliza su traslado.
    @Transactional
    public Traslado cambiarEstado(Long id, String estado, Authentication authentication) {
        Traslado traslado = buscarPorId(id);
        if (!obtenerRol(authentication).equals("CONDUCTOR")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el conductor asignado puede cambiar el estado");
        }
        if (!perteneceAlConductor(traslado, authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Este traslado no está asignado a tu usuario");
        }
        return aplicarCambioEstado(traslado, estado);
    }

    @Transactional
    public void eliminar(Long id, Authentication authentication) {
        exigirAdministrador(authentication);
        Traslado traslado = buscarPorId(id);
        repository.delete(traslado);
    }

    @Transactional(readOnly = true)
    public List<Traslado> listarTodosParaReportes() {
        return repository.findAll();
    }

    // Flujo permitido: Asignado -> En Curso -> Finalizado.
    private Traslado aplicarCambioEstado(Traslado traslado, String estadoSolicitado) {
        if (esVacio(estadoSolicitado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Debes indicar el nuevo estado del traslado");
        }

        String nuevo;
        if (estadoSolicitado.trim().equalsIgnoreCase(EN_CURSO)) {
            nuevo = EN_CURSO;
        } else if (estadoSolicitado.trim().equalsIgnoreCase(FINALIZADO)) {
            nuevo = FINALIZADO;
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El conductor solo puede cambiar el estado a En Curso o Finalizado");
        }

        boolean permitido = (nuevo.equals(EN_CURSO) && ASIGNADO.equalsIgnoreCase(traslado.getEstado()))
                || (nuevo.equals(FINALIZADO) && EN_CURSO.equalsIgnoreCase(traslado.getEstado()));
        if (!permitido) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede pasar de " + traslado.getEstado() + " a " + nuevo);
        }

        traslado.setEstado(nuevo);
        Traslado guardado = repository.save(traslado);
        notificar(guardado.getSolicitanteUsuario(), "Traslado " + nuevo.toLowerCase(Locale.ROOT),
                "Tu traslado #" + guardado.getId() + " ahora está: " + nuevo);
        return guardado;
    }

    private void notificar(String correo, String titulo, String mensaje) {
        if (esVacio(correo)) return;
        notificacionService.crear(new NotificacionRequest(correo, titulo, mensaje));
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    // ¿El conductor ya tiene otro traslado Asignado o En Curso en esa fecha y hora?
    private boolean hayConflicto(Long idTraslado, String conductor, String fecha, String hora) {
        return repository.findAll().stream().anyMatch(otro ->
                !otro.getId().equals(idTraslado)
                        && esMismoCorreo(otro.getConductorAsignado(), conductor)
                        && textoIgual(otro.getFecha(), fecha)
                        && textoIgual(otro.getHora(), hora)
                        && (ASIGNADO.equalsIgnoreCase(otro.getEstado())
                        || EN_CURSO.equalsIgnoreCase(otro.getEstado())));
    }

    private boolean textoIgual(String a, String b) {
        return a != null && b != null && a.trim().equals(b.trim());
    }

    private Traslado buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Traslado no encontrado: " + id));
    }

    private void verificarLectura(Traslado traslado, Authentication authentication) {
        String rol = obtenerRol(authentication);
        if (rol.equals("ADMINISTRADOR")) return;
        if (rol.equals("PASAJERO") && esMismoCorreo(traslado.getSolicitanteUsuario(), authentication.getName())) return;
        if (rol.equals("CONDUCTOR") && perteneceAlConductor(traslado, authentication.getName())) return;
        throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "No tienes permiso para consultar este traslado");
    }

    private boolean perteneceAlConductor(Traslado traslado, String correo) {
        if (traslado.getConductorAsignado() == null) return false;
        if (esMismoCorreo(traslado.getConductorAsignado(), correo)) return true;

        Usuario usuario = usuarioRepository.findByCorreo(correo).orElse(null);
        if (usuario == null) return false;
        Conductor conductor = conductorRepository.findByUsuarioId(usuario.getId()).orElse(null);
        if (conductor == null) return false;
        String nombreCompleto = (conductor.getNombre() + " " + conductor.getApellido()).trim();
        return traslado.getConductorAsignado().trim().equalsIgnoreCase(nombreCompleto);
    }

    private boolean esMismoCorreo(String valor, String correo) {
        return valor != null && correo != null
                && valor.trim().toLowerCase(Locale.ROOT).equals(correo.trim().toLowerCase(Locale.ROOT));
    }

    private String obtenerRol(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión");
        }
        return authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Rol no reconocido"));
    }

    private void exigirAdministrador(Authentication authentication) {
        if (!obtenerRol(authentication).equals("ADMINISTRADOR")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el administrador puede realizar esta acción");
        }
    }

    private void copiarDatos(TrasladoRequest request, Traslado entity) {
        entity.setOrigen(request.origen());
        entity.setDestino(request.destino());
        entity.setFecha(request.fecha());
        entity.setHora(request.hora());
        entity.setNumeroVuelo(request.numeroVuelo());
        if (request.estado() != null) entity.setEstado(request.estado());
        if (request.conductorAsignado() != null) entity.setConductorAsignado(request.conductorAsignado());
        if (request.solicitanteUsuario() != null) entity.setSolicitanteUsuario(request.solicitanteUsuario());
    }
}
