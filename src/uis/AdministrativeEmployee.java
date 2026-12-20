package uis;

import java.time.LocalDate;
import java.util.*;

public class AdministrativeEmployee extends Employee {

    public AdministrativeEmployee(int ssNo, String name, String email) {
        super(ssNo, name, email);
    }

    public String role() {
        return "Административный сотрудник";
    }
}
