package uce.edu.web.api.auth.interfaces;

import java.time.Instant;
import java.util.Set;

import io.smallrye.jwt.build.Jwt;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import uce.edu.web.api.auth.application.UsuarioService;
import uce.edu.web.api.auth.application.representation.UsuarioRepresentation;



@Path("/auth")
public class AuthResource {

    @Inject
    UsuarioService usuarioService;

    @GET
    @Path("/token")
    @Produces(MediaType.APPLICATION_JSON)
    public Response token(
            @QueryParam("usuario") String user,
            @QueryParam("password") String password,
            @QueryParam("rol") String rol) {

        if (rol == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"El parámetro 'rol' es obligatorio.\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        UsuarioRepresentation usuario = usuarioService.validarCredenciales(user, password);

        if (usuario != null) {
            String issuer = "vehiculo-auth";
            long ttl = 3600;

            Instant now = Instant.now();
            Instant exp = now.plusSeconds(ttl);

            String jwt = Jwt.issuer(issuer)
                    .subject(user)
                    .groups(Set.of(rol))
                    .claim("rol", rol)
                    .issuedAt(now)
                    .expiresAt(exp)
                    .sign();

            TokenResponse tokenResponse = new TokenResponse(jwt, exp.getEpochSecond(), rol, usuario.id, usuario.usuario);
            return Response.ok(tokenResponse).build();
        } else {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\":\"Credenciales inválidas\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

    public static class TokenResponse {
        public String accessToken;
        public long expiresAt;
        public String role;
        public Long id;
        public String usuario;

        public TokenResponse() {
        }

        public TokenResponse(String accessToken, long expiresAt, String role, Long id, String usuario) {
            this.accessToken = accessToken;
            this.expiresAt = expiresAt;
            this.role = role;
            this.id = id;
            this.usuario = usuario;
        }
    }
}