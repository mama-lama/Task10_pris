package uis;

import java.time.LocalDate;
import java.util.*;

public class Institute {
    public final String name;
    public final String address;

    Institute(String name, String address) {
        this.name = Employee.required(name);
        this.address = Employee.required(address);
    }
}
