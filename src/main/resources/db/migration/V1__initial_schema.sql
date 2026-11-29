-- Create Employee table
CREATE TABLE employee (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          email VARCHAR(255) DEFAULT NULL,
                          name VARCHAR(255) DEFAULT NULL,
                          PRIMARY KEY (id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_0900_ai_ci;


-- Create Expenses table
CREATE TABLE expenses (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          amount DECIMAL(12,2) NOT NULL,
                          category VARCHAR(50) NOT NULL,
                          description VARCHAR(500) DEFAULT NULL,
                          expense_date DATE NOT NULL,
                          status ENUM('APPROVED','REJECTED','SUBMITTED') NOT NULL,
                          employee_id BIGINT NOT NULL,

                          PRIMARY KEY (id),

                          KEY FKjexm3qsody3th79f6nqfchyww (employee_id),

                          CONSTRAINT FKjexm3qsody3th79f6nqfchyww
                              FOREIGN KEY (employee_id)
                                  REFERENCES employee (id)

) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_0900_ai_ci;