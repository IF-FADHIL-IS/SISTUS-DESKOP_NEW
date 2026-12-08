CREATE TABLE IF NOT EXISTS kehadiran (
  id_kehadiran INT(11) NOT NULL AUTO_INCREMENT,
  id_pendaftaran INT(11) NOT NULL,
  pertemuan INT(11) NOT NULL,
  tanggal DATE NOT NULL,
  status ENUM('HADIR','IZIN','SAKIT','ALPA') NOT NULL DEFAULT 'HADIR',
  keterangan VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (id_kehadiran),
  UNIQUE KEY uk_pendaftaran_pertemuan (id_pendaftaran, pertemuan),
  KEY id_pendaftaran (id_pendaftaran),
  CONSTRAINT kehadiran_ibfk_1 FOREIGN KEY (id_pendaftaran) REFERENCES pendaftaran (id_pendaftaran)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
