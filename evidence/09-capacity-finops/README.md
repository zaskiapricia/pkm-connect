

\# Evidence 09 — Capacity \& FinOps



\## 1. Overview



Evidence ini mendokumentasikan konfigurasi kebutuhan resource aplikasi PKM Connect, bukti Horizontal Pod Autoscaler (HPA), serta simulasi estimasi biaya infrastruktur cloud menggunakan AWS Pricing Calculator.



\## 2. Evidence Documentation



| Parameter | Description |

|---|---|

| Scope | Capacity planning dan FinOps untuk aplikasi PKM Connect. |

| Owner | Anggota 3 — Evidence 09. |

| Source/Version | Kubernetes Deployment manifest, HPA evidence dari Evidence 08, dan AWS Pricing Calculator. |

| Timestamp | 23 November 2026 (WIB). |

| Method | Pemeriksaan konfigurasi resource pada Deployment manifest, dokumentasi HPA, dan simulasi biaya AWS. |

| Observation | Deployment menetapkan resource requests CPU 100m dan memory 192Mi, serta limits CPU 500m dan memory 512Mi. HPA dikonfigurasi dengan minimum 1 dan maksimum 3 replicas, dengan target utilisasi CPU 50%. Estimasi AWS menghasilkan biaya US$33.83 per bulan. |

| Interpretation | Resource requests dan limits membantu mengatur alokasi serta batas penggunaan resource container. HPA memungkinkan jumlah replica aplikasi disesuaikan berdasarkan utilisasi CPU. Estimasi AWS memberikan gambaran biaya dasar untuk satu server dan storage. |

| Limitation | Bukti HPA berasal dari cluster capstone anggota tim pada Evidence 08, bukan cluster lokal Anggota 3. Pengujian scale-up berbeban belum dilakukan. Estimasi AWS merupakan simulasi dan belum mencakup seluruh biaya operasional. |

| Decision Supported | Menjadi dasar awal perencanaan kapasitas resource Kubernetes dan estimasi biaya infrastruktur cloud. |



\## 3. Resource Requests and Limits



Berdasarkan konfigurasi pada `templates/gitops-repo/base/deployment.yaml`:



| Resource | Requests | Limits |

|---|---:|---:|

| CPU | 100m | 500m |

| Memory | 192Mi | 512Mi |



\*\*Evidence:\*\* `09-01-resource-limits.png`



Konfigurasi ini menetapkan kebutuhan minimum resource container melalui requests dan batas maksimum penggunaan resource melalui limits.



Catatan: Screenshot menunjukkan konfigurasi pada Deployment manifest, bukan bukti bahwa Deployment tersebut sedang berjalan pada cluster lokal Anggota 3.



\## 4. Horizontal Pod Autoscaler (HPA)



Konfigurasi HPA pada Evidence 08:



| Parameter | Value |

|---|---|

| Target Deployment | capstone-app |

| Minimum replicas | 1 |

| Maximum replicas | 3 |

| Metric | CPU utilization |

| Target utilization | 50% |



\*\*Evidence:\*\*

\- `09-02-hpa-status.png`

\- `09-03-hpa-describe.png`



Berdasarkan Evidence 08, HPA menunjukkan kondisi `AbleToScale: True` dan `ScalingActive: True`. Namun, pengujian beban untuk membuktikan scale-up aktual belum dilakukan.



Catatan: Screenshot HPA berasal dari cluster capstone yang digunakan anggota tim pada Evidence 08. Cluster lokal Anggota 3 tidak menjalankan namespace `capstone` saat pemeriksaan dilakukan.



\## 5. AWS Monthly Cost Estimation



Simulasi dilakukan menggunakan AWS Pricing Calculator dengan asumsi satu virtual machine untuk menjalankan aplikasi dan database.



\### Configuration Assumptions



| Parameter | Configuration |

|---|---|

| Cloud Provider | Amazon Web Services (AWS) |

| Region | Asia Pacific (Jakarta) |

| Compute Service | Amazon EC2 |

| Instance Type | t4g.medium |

| vCPU | 2 |

| Memory | 4 GiB |

| Operating System | Linux |

| Tenancy | Shared Instances |

| Purchasing Option | On-Demand |

| Workload | Constant usage |

| Instance Count | 1 |

| Monthly Usage | 730 hours |

| Storage Service | Amazon EBS |

| Storage Type | General Purpose SSD (gp3) |

| Storage Capacity | 30 GB |

| Snapshot | No snapshot storage |



\### Estimated Monthly Cost



| Service | Estimated Monthly Cost |

|---|---:|

| EC2 t4g.medium | US$30.95 |

| EBS gp3 30 GB | US$2.88 |

| \*\*Total\*\* | \*\*US$33.83\*\* |



\*\*Evidence:\*\* `09-04-cloud-cost-estimate.png`



\### Cost Estimation Limitations



\- Estimasi menggunakan simulasi AWS Pricing Calculator, bukan resource AWS yang benar-benar dijalankan.

\- Perhitungan menggunakan asumsi satu EC2 instance selama 730 jam per bulan.

\- Aplikasi dan database diasumsikan berjalan pada satu virtual machine.

\- Konfigurasi Linux merupakan asumsi sistem operasi server cloud dan tidak mengubah sistem operasi laptop pengembang.

\- Jumlah replica HPA (1–3) merupakan jumlah pod aplikasi, bukan jumlah EC2 instance.

\- Biaya transfer data, domain, backup eksternal, layanan tambahan, dan pajak belum diperhitungkan.

\- Infrastruktur single-instance belum menyediakan high availability.



\## 6. Conclusion



Hasil capacity planning menunjukkan konfigurasi resource aplikasi menggunakan CPU requests 100m, memory requests 192Mi, CPU limits 500m, dan memory limits 512Mi. HPA dikonfigurasi untuk mendukung 1–3 replicas berdasarkan target utilisasi CPU 50%.



Simulasi AWS menghasilkan estimasi biaya dasar sebesar \*\*US$33.83 per bulan\*\* untuk satu EC2 t4g.medium dan EBS gp3 30 GB. Angka ini merupakan estimasi awal untuk mendukung pertimbangan kapasitas dan biaya infrastruktur PKM Connect.



