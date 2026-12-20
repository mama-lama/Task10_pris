package uis;

import java.time.LocalDate;
import java.util.*;

public class Participation {
    public final ResearchAssociate member; // uml: 0..* -- 1
    public final int hours;

    Participation(ResearchAssociate member, int hours) {
        if (hours <= 0) throw new IllegalArgumentException("Число часов должно быть больше нуля.");
        this.member = Objects.requireNonNull(member);
        this.hours = hours;
    }
}
