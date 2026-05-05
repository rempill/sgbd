INSERT INTO banks(name) VALUES
('BT Bank'),
('BCR Bank'),
('ING Bank');

INSERT INTO accounts(bank_id, iban, owner_name, balance, currency) VALUES
(1, 'RO49AAAA1B31007593840000', 'Andrei Pop', 1200.50, 'RON'),
(1, 'RO49AAAA1B31007593840001', 'Maria Ionescu', 5300.00, 'EUR'),
(2, 'RO49AAAA1B31007593840002', 'Paul Stan', 250.75, 'RON'),
(2, 'RO49AAAA1B31007593840003', 'Ioana Nistor', 15000.00, 'USD'),
(3, 'RO49AAAA1B31007593840004', 'Radu Ene', 975.00, 'RON'),
(3, 'RO49AAAA1B31007593840005', 'Elena Dima', 4300.90, 'EUR');

INSERT INTO holders(full_name, email) VALUES
('Andrei Pop', 'andrei.pop@example.com'),
('Maria Ionescu', 'maria.ionescu@example.com'),
('Paul Stan', 'paul.stan@example.com'),
('Ioana Nistor', 'ioana.nistor@example.com');

INSERT INTO account_holders(account_id, holder_id, role_name) VALUES
(1, 1, 'PRIMARY'),
(2, 2, 'PRIMARY'),
(3, 3, 'PRIMARY'),
(4, 4, 'PRIMARY'),
(5, 1, 'CO_OWNER'),
(5, 2, 'CO_OWNER'),
(6, 2, 'PRIMARY');
