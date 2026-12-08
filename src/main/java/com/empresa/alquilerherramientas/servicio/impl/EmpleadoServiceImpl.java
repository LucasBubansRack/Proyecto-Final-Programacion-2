package com.empresa.alquilerherramientas.servicio.impl;

import com.empresa.alquilerherramientas.dto.EmpleadoForm;
import com.empresa.alquilerherramientas.excepciones.RecursoNoEncontradoException;
import com.empresa.alquilerherramientas.excepciones.ReglaNegocioException;
import com.empresa.alquilerherramientas.modelo.*;
import com.empresa.alquilerherramientas.repositorio.EmpleadoRepositorio;
import com.empresa.alquilerherramientas.servicio.EmpleadoService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

@Service
public class EmpleadoServiceImpl implements EmpleadoService {
    private final EmpleadoRepositorio empleadoRepositorio;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    public EmpleadoServiceImpl(EmpleadoRepositorio empleadoRepositorio) {
        this.empleadoRepositorio = empleadoRepositorio;
    }
    @Override @Transactional(readOnly=true)
    public List<Empleado> listar() { return empleadoRepositorio.findAll(); }
    @Override @Transactional(readOnly=true)
    public Empleado obtenerPorId(Long id) {
        return empleadoRepositorio.findById(id).orElseThrow(() ->
            new RecursoNoEncontradoException("No existe el empleado con id " + id));
    }
    @Override @Transactional
    public Empleado administrar(EmpleadoForm form, Long operadorId) {
        List<Empleado> cuentas = empleadoRepositorio.bloquearCuentas();
        validarOperador(cuentas, operadorId);
        Empleado actual = form.getId() == null ? new Empleado() : obtenerPorId(form.getId());
        if (Objects.equals(actual.getId(), operadorId)
                && (!form.isActivo() || form.getRol() != Rol.ADMINISTRADOR)) {
            throw new ReglaNegocioException("No puede quitarse su propio acceso de administrador.");
        }
        validarUltimoAdmin(actual, form.getRol(), form.isActivo(), cuentas);
        validarDatos(form);
        empleadoRepositorio.findByUsernameIgnoreCase(form.getUsername().trim())
            .filter(e -> !Objects.equals(e.getId(), form.getId()))
            .ifPresent(e -> { throw new ReglaNegocioException("Ese nombre de usuario ya existe."); });
        String password = form.getPassword();
        if (password == null || password.isEmpty()) {
            if (form.getId() == null) throw new ReglaNegocioException("La contrasena es obligatoria al crear la cuenta.");
        } else {
            if (password.length() < 4 || password.getBytes(StandardCharsets.UTF_8).length > 72)
                throw new ReglaNegocioException("La contrasena debe tener al menos 4 caracteres y no superar 72 bytes.");
            actual.setPassword(encoder.encode(password));
        }
        actual.setNombre(form.getNombre().trim());
        actual.setApellido(form.getApellido().trim());
        actual.setUsername(form.getUsername().trim());
        actual.setRol(form.getRol());
        actual.setActivo(form.isActivo());
        return empleadoRepositorio.save(actual);
    }
    private void validarDatos(EmpleadoForm form) {
        if (form.getNombre() == null || form.getNombre().isBlank() || form.getNombre().length() > 100
                || form.getApellido() == null || form.getApellido().isBlank() || form.getApellido().length() > 100
                || form.getUsername() == null || !form.getUsername().matches("[a-zA-Z0-9._-]{3,60}")
                || form.getRol() == null)
            throw new ReglaNegocioException("Revise nombre, apellido, usuario y rol.");
    }
    private void validarOperador(List<Empleado> cuentas, Long id) {
        if (id == null || cuentas.stream().noneMatch(e -> Objects.equals(e.getId(), id)
                && Boolean.TRUE.equals(e.getActivo()) && e.getRol() == Rol.ADMINISTRADOR))
            throw new ReglaNegocioException("Solo un administrador activo puede gestionar cuentas.");
    }
    private void validarUltimoAdmin(Empleado actual, Rol nuevoRol, boolean activo, List<Empleado> cuentas) {
        if (actual.getId() != null && actual.getRol() == Rol.ADMINISTRADOR
                && Boolean.TRUE.equals(actual.getActivo()) && (!activo || nuevoRol != Rol.ADMINISTRADOR)
                && cuentas.stream().filter(e -> e.getRol() == Rol.ADMINISTRADOR
                    && Boolean.TRUE.equals(e.getActivo())).count() <= 1)
            throw new ReglaNegocioException("Debe quedar al menos un administrador activo.");
    }
    @Override @Transactional
    public void darDeBaja(Long id, Long operadorId) {
        List<Empleado> cuentas = empleadoRepositorio.bloquearCuentas();
        validarOperador(cuentas, operadorId);
        if (Objects.equals(id, operadorId))
            throw new ReglaNegocioException("No puede dar de baja su propia cuenta.");
        Empleado actual = obtenerPorId(id);
        validarUltimoAdmin(actual, actual.getRol(), false, cuentas);
        actual.setActivo(false);
        empleadoRepositorio.save(actual);
    }
    /** Compatibilidad con carga interna de datos: no se expone en el controlador. */
    @Override @Transactional
    public Empleado guardar(Empleado empleado) {
        if (empleado.getPassword() != null && !esHash(empleado.getPassword()))
            empleado.setPassword(encoder.encode(empleado.getPassword()));
        return empleadoRepositorio.save(empleado);
    }
    @Override @Transactional
    public void eliminar(Long id) {
        Empleado actual = obtenerPorId(id);
        validarUltimoAdmin(actual, actual.getRol(), false, empleadoRepositorio.bloquearCuentas());
        actual.setActivo(false);
        empleadoRepositorio.save(actual);
    }
    private boolean esHash(String password) {
        return password != null && password.matches("^\\$2[aby]\\$.*");
    }
    @Override @Transactional
    public Empleado autenticar(String username, String password) {
        if (username == null || password == null) return null;
        Empleado empleado = empleadoRepositorio.findByUsernameIgnoreCase(username.trim()).orElse(null);
        if (empleado == null || !Boolean.TRUE.equals(empleado.getActivo()) || empleado.getPassword() == null) return null;
        if (esHash(empleado.getPassword()))
            return encoder.matches(password, empleado.getPassword()) ? empleado : null;
        // Compatibilidad con cuentas del ZIP anterior: migrar al iniciar sesion correctamente.
        if (!empleado.getPassword().equals(password)) return null;
        empleado.setPassword(encoder.encode(password));
        return empleadoRepositorio.save(empleado);
    }
}
