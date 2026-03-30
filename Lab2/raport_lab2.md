# Raport: Demonstratii Concurenta si Niveluri de Izolare in PostgreSQL

## 1. Explicatia problemelor de concurenta demonstrate

### Dirty Read
**Descriere:** O tranzactie citeste date necomise de alta tranzactie. In PostgreSQL, acest lucru nu este posibil (READ UNCOMMITTED se comporta ca READ COMMITTED).

### Non-Repeatable Read
**Descriere:** O tranzactie citeste de doua ori aceeasi valoare, dar intre citiri alta tranzactie modifica si comite acea valoare. La READ COMMITTED, valorile pot diferi.

### Phantom Read
**Descriere:** O tranzactie executa de doua ori aceeasi interogare (ex: COUNT), iar intre executii alta tranzactie insereaza date relevante. La REPEATABLE READ, PostgreSQL previne aparitia phantoms.

### Lost Update
**Descriere:** Doua tranzactii citesc aceeasi valoare, calculeaza si scriu inapoi, pierzand una dintre actualizari daca nu se foloseste blocare explicita sau SERIALIZABLE.

### Deadlock
**Descriere:** Doua tranzactii blocheaza resurse in ordine inversa, generand un deadlock. PostgreSQL detecteaza si anuleaza una dintre tranzactii.

---

## 2. Log-uri pentru fiecare demonstratie

### Dirty Read Demo
```text
[A] BEGIN TRANSACTION
[A] Salary updated to 10000 (not committed)
[B] BEGIN TRANSACTION (READ UNCOMMITTED)
[B] Read salary: 5000
[A] Rollback performed!
```

### Non-Repeatable Read Demo
```text
[A] BEGIN TRANSACTION (READ COMMITTED)
[A] First read: 5000
[B] BEGIN TRANSACTION
[B] Updated salary to 12000 and committed
[A] Second read: 12000
```

### Phantom Read Demo
```text
[A] BEGIN TRANSACTION (REPEATABLE READ)
[A] First count: 2
[B] BEGIN TRANSACTION
[B] Inserted new employee and committed
[A] Second count: 2
```

### Lost Update Demo
```text
[A] BEGIN TRANSACTION
[A] Read salary: 5000
[A] Calculated new salary: 6000
[B] BEGIN TRANSACTION
[B] Read salary: 5000
[B] Calculated new salary: 5500
[B] Updated salary to 5500 and committed
[A] Updated salary to 6000 and committed
```

### Deadlock Demo
```text
[A] BEGIN TRANSACTION
[A] Updated salary for id=1, waiting 2s
[B] BEGIN TRANSACTION
[B] Updated salary for id=2, waiting 2s
[B] Updated salary for id=1 and committed
[A] Deadlock detected: ERROR: deadlock detected
Detail: Process 1268 waits for ShareLock on transaction 16436; blocked by process 5188.
Process 5188 waits for ShareLock on transaction 16435; blocked by process 1268.
Hint: See server log for query details.
Where: while updating tuple (0,7) in relation "employees"
```

---

## 3. Analiza nivelurilor de izolare

- **READ COMMITTED:** Default in PostgreSQL. Previne dirty reads, permite non-repeatable reads si phantom reads. Potrivit pentru majoritatea aplicatiilor OLTP.
- **REPEATABLE READ:** Previne dirty si non-repeatable reads, dar nu intotdeauna phantom reads in alte SGBD-uri (in PostgreSQL, phantoms sunt prevenite). Util pentru rapoarte sau procese critice de consistenta.
- **SERIALIZABLE:** Cel mai strict, simuleaza executie seriala. Previne toate problemele de concurenta, dar cu cost de performanta. Folosit pentru tranzactii critice unde consistenta e esentiala.

---

## 4. Analiza performantei inserarilor in batch

| Metoda                | Timp mediu (ms) |
|-----------------------|-----------------|
| Auto-commit           | 730             |
| Batch commit (100)    | 334             |
| Single Tx Batch (50)  | 145             |

> ![img.png](img.png)

**Concluzii:**
- Inserarea cu auto-commit este cea mai lenta (fiecare inserare e o tranzactie separata).
- Commit in batch reduce drastic timpul (mai putine tranzactii).
- Batch cu o singura tranzactie si executare in lot este de obicei cea mai rapida.

---

## 5. Compromisuri intre performanta si consistenta datelor
- Niveluri de izolare mai stricte cresc consistenta, dar pot reduce performanta (blocari, deadlock-uri, retry-uri).
- Batch processing creste performanta, dar daca nu e gestionat corect poate duce la inconsistente sau pierderi de date in caz de erori.

---

## 6. Scenarii din lumea reala pentru fiecare nivel de izolare
- **READ COMMITTED:** Aplicatii web, e-commerce, unde consistenta stricta nu e critica la fiecare citire.
- **REPEATABLE READ:** Rapoarte financiare, procese de audit, unde datele nu trebuie sa se schimbe pe durata tranzactiei.
- **SERIALIZABLE:** Transferuri bancare, procese critice de reconciliere, unde orice anomalie de concurenta trebuie eliminata.

---

