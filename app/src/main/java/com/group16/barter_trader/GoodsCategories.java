package com.group16.barter_trader;

import java.util.Objects;

public class GoodsCategories {
    private String name;

    public GoodsCategories() {
        // Default constructor required for Firebase
    }

    public GoodsCategories(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {

        // If the object is compared with itself then return true
        if (o == this) {
            return true;
        }

        /* Check if o is an instance of Complex or not
          "null instanceof [type]" also returns false */
        if (!(o instanceof GoodsCategories)) {
            return false;
        }

        // typecast o to Complex so that we can compare data members
        GoodsCategories c = (GoodsCategories) o;

        // Compare the data members and return accordingly
        return name == c.name;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}