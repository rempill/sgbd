# Raport: Demonstratii Concurenta si Niveluri de Izolare in PostgreSQL

## 1. Probleme de concurenta demonstrate

### Dirty Read
O tranzactie citeste date necomise de alta tranzactie.

### Non-Repeatable Read
O tranzactie citeste aceeasi inregistrare de doua ori, iar intre citiri alta tranzactie o modifica si o comite.

### Phantom Read
O tranzactie executa aceeasi interogare de doua ori, iar intre executii alta tranzactie insereaza un rand nou care schimba rezultatul.

### Lost Update
Doua tranzactii citesc aceeasi valoare, calculeaza modificari diferite si scriu inapoi, astfel incat una dintre actualizari se pierde daca nu este controlata concurenta.

### Deadlock
Doua tranzactii blocheaza resurse in ordine inversa si ajung sa se astepte reciproc. PostgreSQL detecteaza deadlock-ul si anuleaza una dintre tranzactii.

---

## 2. Log-uri pentru fiecare demonstratie

### Dirty Read Demo
```text
--- Dirty Read Demo ---
[Phase 1] Permissive/default behavior
[A] BEGIN TRANSACTION
[A] Salary updated to 10000 (not committed)
[B] BEGIN TRANSACTION (READ UNCOMMITTED)
[B] Read salary: 5000
[A] Rollback performed!
[Phase 2] Strict isolation / prevented case
[A] BEGIN TRANSACTION
[A] Salary updated to 11000 (not committed)
[B] BEGIN TRANSACTION (SERIALIZABLE)
[B] Read salary: 5000
[B] COMMIT
[A] Rollback performed!
```

### Non-Repeatable Read Demo
```text
--- Non-Repeatable Read Demo ---
[Phase 1] Permissive/default behavior
[A] BEGIN TRANSACTION (READ COMMITTED)
[A] First read: 5000
[B] BEGIN TRANSACTION
[B] Updated salary to 12000 and committed
[A] Second read: 12000
[Phase 2] Strict isolation / prevented case
[A] BEGIN TRANSACTION (REPEATABLE READ)
[A] First read: 12000
[B] BEGIN TRANSACTION
[B] Updated salary to 13000 and committed
[A] Second read: 12000
```

### Phantom Read Demo
```text
--- Phantom Read Demo ---
[Phase 1] Permissive/default behavior
[A] BEGIN TRANSACTION (REPEATABLE READ)
[A] First count: 2
[B] BEGIN TRANSACTION
[B] Inserted new employee and committed
[A] Second count: 2
[Phase 2] Strict isolation / prevented case
[A] BEGIN TRANSACTION (SERIALIZABLE)
[A] First count: 3
[B] BEGIN TRANSACTION
[B] Inserted new employee and committed
[A] Second count: 3
```

### Lost Update Demo
```text
--- Lost Update Demo ---
[Phase 1] Permissive/default behavior
[A] BEGIN TRANSACTION
[A] Read salary: 5000
[A] Calculated new salary: 6000
[B] BEGIN TRANSACTION
[B] Read salary: 5000
[B] Calculated new salary: 5500
[B] Updated salary to 5500 and committed
[A] Updated salary to 6000 and committed
[Phase 2] Strict isolation / prevented case
[A] BEGIN TRANSACTION (SERIALIZABLE)
[A] Read salary: 6000
[A] Calculated new salary: 7000
[B] BEGIN TRANSACTION (SERIALIZABLE)
[B] Read salary: 6000
[B] Calculated new salary: 6500
[B] Updated salary to 6500 and committed
[A] Error: ERROR: could not serialize access due to concurrent update
```

### Deadlock Demo
```text
--- Deadlock Demo ---
[Phase 1] Deadlock scenario (opposite lock order)
[B] BEGIN TRANSACTION
[A] BEGIN TRANSACTION
[B] Updated salary for id=2, waiting 2s
[A] Updated salary for id=1, waiting 2s
[B] Deadlock detected: ERROR: deadlock detected
  Detail: Process 1676 waits for ShareLock on transaction 62068; blocked by process 10796.
Process 10796 waits for ShareLock on transaction 62067; blocked by process 1676.
  Hint: See server log for query details.
  Where: while updating tuple (0,4) in relation "employees"
[A] Updated salary for id=2 and committed
[Phase 2] Correct lock order (no deadlock)
[B] BEGIN TRANSACTION
[A] BEGIN TRANSACTION
[A] Updated salary for id=1, waiting 2s
[A] Updated salary for id=2 and committed
[B] Updated salary for id=1, waiting 2s
[B] Updated salary for id=2 and committed
```

---

## 3. Analiza nivelurilor de izolare

- **READ COMMITTED:** bun pentru majoritatea aplicatiilor. Previne dirty reads.
- **REPEATABLE READ:** bun cand vrei aceleasi valori pe durata tranzactiei.
- **SERIALIZABLE:** cel mai sigur, dar si cel mai costisitor.

### Observatie pentru PostgreSQL
- `READ UNCOMMITTED` nu ofera dirty reads reale in PostgreSQL.
- `REPEATABLE READ` in PostgreSQL ofera o vedere consistenta si ajuta la prevenirea rezultatelor instabile intre citiri.

---

## 4. Analiza performantei inserarilor in batch

### Metode comparate
1. Auto-commit
2. Commit la fiecare 100 de inserari
3. O singura tranzactie cu batch execution

### Tabel rezultate
| Run | Auto-commit (ms) | Batch commit (ms) | Single tx batch (ms) |
|---|-----------------:|------------------:|---------------------:|
| 1 |             1207 |               701 |                  166 |
| 2 |             1298 |               482 |                  151 |
| 3 |             1128 |               410 |                  165 |
| Average |          1211 |               531 |                  160 |

### Grafic
- ![img_1.png](img_1.png)

### Concluzie
- Auto-commit este in general cel mai lent.
- Commit-ul in loturi reduce costul tranzactiilor.
- O singura tranzactie cu batch este de obicei cea mai rapida.

---

## 5. Compromisuri intre performanta si consistenta datelor

- Izolare mai stricta inseamna mai multa consistenta, dar si mai putina concurenta.
- Batch processing creste performanta, dar trebuie gestionat corect cu rollback la erori.
- Pentru date critice, consistenta este mai importanta decat viteza.

---

## 6. Scenarii reale potrivite

- **READ COMMITTED:** aplicatii web obisnuite, comenzi, inventar.
- **REPEATABLE READ:** rapoarte, exporturi, analize.
- **SERIALIZABLE:** banci, contabilitate, operatii critice.

---

## 7. Note finale

- Aplicatia foloseste doua conexiuni separate pentru fiecare demo concurent.
- Deadlock-ul este detectat si raportat.
- Batch performance este afisata in tabel pentru fiecare run si in grafic doar ca medie.
- Log-urile pot fi copiate direct din aplicatie si lipite aici.
