package id.ac.upnvj;

import io.agroal.api.AgroalDataSource;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.*;
import java.util.*;

@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class IdeaResource {

    @Inject
    AgroalDataSource dataSource;

    public record CreateIdeaRequest(
        String judul,
        String deskripsi,
        String jenisPkm,
        Long mahasiswaId,
        Long dosenId
    ) {}

    public record RejectRequest(String reason) {}

    @POST
    @Path("/mahasiswa/ideas")
    @Transactional
    public Response submitIdea(CreateIdeaRequest request) throws SQLException {
        if (request == null
            || request.judul() == null || request.judul().isBlank()
            || request.deskripsi() == null || request.deskripsi().isBlank()
            || request.jenisPkm() == null || request.jenisPkm().isBlank()
            || request.mahasiswaId() == null
            || request.dosenId() == null) {
            return Response.status(400)
                .entity(Map.of("message", "Semua field wajib diisi"))
                .build();
        }

        try (Connection conn = dataSource.getConnection()) {
            if (!exists(conn, "mahasiswa", request.mahasiswaId())
                || !exists(conn, "dosen", request.dosenId())) {
                return Response.status(404)
                    .entity(Map.of("message", "Mahasiswa atau dosen tidak ditemukan"))
                    .build();
            }

            String sql = """
                INSERT INTO pkm_connect.pkm_idea
                (judul, deskripsi, jenis_pkm, mahasiswa_id, dosen_id)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, request.judul().trim());
                stmt.setString(2, request.deskripsi().trim());
                stmt.setString(3, request.jenisPkm().trim());
                stmt.setLong(4, request.mahasiswaId());
                stmt.setLong(5, request.dosenId());

                try (ResultSet rs = stmt.executeQuery()) {
                    rs.next();
                    long id = rs.getLong("id");

                    return Response.status(201)
                        .entity(Map.of(
                            "message", "Pengajuan ide berhasil dibuat",
                            "ideaId", id,
                            "status", "PENDING"
                        ))
                        .build();
                }
            }
        }
    }

    @POST
    @Path("/dosen/ideas/{id}/approve")
    @Transactional
    public Response approveIdea(@PathParam("id") long id) throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            long dosenId;
            String status;

            String selectSql = """
                SELECT dosen_id, status
                FROM pkm_connect.pkm_idea
                WHERE id = ?
                FOR UPDATE
                """;

            try (PreparedStatement stmt = conn.prepareStatement(selectSql)) {
                stmt.setLong(1, id);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        return Response.status(404)
                            .entity(Map.of("message", "Pengajuan tidak ditemukan"))
                            .build();
                    }
                    dosenId = rs.getLong("dosen_id");
                    status = rs.getString("status");
                }
            }

            if (!"PENDING".equals(status)) {
                return Response.status(409)
                    .entity(Map.of("message", "Pengajuan sudah diproses"))
                    .build();
            }

            String quotaSql = """
                UPDATE pkm_connect.dosen
                SET kuota_terpakai = kuota_terpakai + 1
                WHERE id = ?
                AND kuota_terpakai < kuota_total
                """;

            try (PreparedStatement stmt = conn.prepareStatement(quotaSql)) {
                stmt.setLong(1, dosenId);

                if (stmt.executeUpdate() == 0) {
                    return Response.status(409)
                        .entity(Map.of("message", "Kuota dosen sudah penuh"))
                        .build();
                }
            }

            String updateSql = """
                UPDATE pkm_connect.pkm_idea
                SET status = 'APPROVED', reviewed_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;

            try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {
                stmt.setLong(1, id);
                stmt.executeUpdate();
            }

            return Response.ok(Map.of(
                "message", "Pengajuan berhasil disetujui",
                "ideaId", id,
                "status", "APPROVED",
                "quotaUpdated", true
            )).build();
        }
    }

    @POST
    @Path("/dosen/ideas/{id}/reject")
    @Transactional
    public Response rejectIdea(
        @PathParam("id") long id,
        RejectRequest request
    ) throws SQLException {
        if (request == null || request.reason() == null || request.reason().isBlank()) {
            return Response.status(400)
                .entity(Map.of("message", "Alasan penolakan wajib diisi"))
                .build();
        }

        try (Connection conn = dataSource.getConnection()) {
            String status;

            try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT status FROM pkm_connect.pkm_idea WHERE id = ? FOR UPDATE"
            )) {
                stmt.setLong(1, id);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        return Response.status(404)
                            .entity(Map.of("message", "Pengajuan tidak ditemukan"))
                            .build();
                    }
                    status = rs.getString("status");
                }
            }

            if (!"PENDING".equals(status)) {
                return Response.status(409)
                    .entity(Map.of("message", "Pengajuan sudah diproses"))
                    .build();
            }

            try (PreparedStatement stmt = conn.prepareStatement("""
                UPDATE pkm_connect.pkm_idea
                SET status = 'REJECTED',
                    rejection_reason = ?,
                    reviewed_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """)) {
                stmt.setString(1, request.reason().trim());
                stmt.setLong(2, id);
                stmt.executeUpdate();
            }

            return Response.ok(Map.of(
                "message", "Pengajuan berhasil ditolak",
                "ideaId", id,
                "status", "REJECTED"
            )).build();
        }
    }

    @GET
    @Path("/ideas")
    public List<Map<String, Object>> getIdeas() throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();

        String sql = """
            SELECT i.id, i.judul, i.jenis_pkm, i.status,
                   m.nama AS mahasiswa,
                   d.nama AS dosen,
                   i.submitted_at, i.reviewed_at
            FROM pkm_connect.pkm_idea i
            JOIN pkm_connect.mahasiswa m ON m.id = i.mahasiswa_id
            JOIN pkm_connect.dosen d ON d.id = i.dosen_id
            ORDER BY i.id
            """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("id", rs.getLong("id"));
                item.put("judul", rs.getString("judul"));
                item.put("jenisPkm", rs.getString("jenis_pkm"));
                item.put("status", rs.getString("status"));
                item.put("mahasiswa", rs.getString("mahasiswa"));
                item.put("dosen", rs.getString("dosen"));
                item.put("submittedAt", rs.getTimestamp("submitted_at"));
                item.put("reviewedAt", rs.getTimestamp("reviewed_at"));
                results.add(item);
            }
        }

        return results;
    }

    private boolean exists(Connection conn, String table, long id)
        throws SQLException {
        String sql = "SELECT 1 FROM pkm_connect." + table + " WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }
}
