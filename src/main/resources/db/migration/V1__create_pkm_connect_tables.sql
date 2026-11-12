CREATE TABLE mahasiswa (
    id BIGSERIAL PRIMARY KEY,
    nim VARCHAR(20) NOT NULL UNIQUE,
    nama VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE dosen (
    id BIGSERIAL PRIMARY KEY,
    nidn VARCHAR(20) NOT NULL UNIQUE,
    nama VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE,
    kuota_total INTEGER NOT NULL DEFAULT 5,
    kuota_terpakai INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_kuota_valid
        CHECK (
            kuota_total >= 0
            AND kuota_terpakai >= 0
            AND kuota_terpakai <= kuota_total
        )
);

CREATE TABLE pkm_idea (
    id BIGSERIAL PRIMARY KEY,
    judul VARCHAR(200) NOT NULL,
    deskripsi TEXT NOT NULL,
    jenis_pkm VARCHAR(50) NOT NULL,
    mahasiswa_id BIGINT NOT NULL REFERENCES mahasiswa(id),
    dosen_id BIGINT NOT NULL REFERENCES dosen(id),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMPTZ,
    rejection_reason TEXT,
    CONSTRAINT chk_idea_status
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);

CREATE INDEX idx_pkm_idea_mahasiswa ON pkm_idea(mahasiswa_id);
CREATE INDEX idx_pkm_idea_dosen_status ON pkm_idea(dosen_id, status);
