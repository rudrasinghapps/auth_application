package com.auth.auth_application.helpher;

import java.util.UUID;

public class StudentHelpher {

    public static UUID parseUUID(String uuid){
        return UUID.fromString(uuid);
    }
}
