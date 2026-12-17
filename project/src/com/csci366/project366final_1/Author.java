package com.csci366.project366final_1;

/**
 *
 * @author James Gulbranson
 */
public class Author {
    
    private int authorId;
    private String firstName;
    private String lastName;
    
    public Author(int authorId, String firstName, String lastName) {
        this.authorId = authorId;
        this.firstName = firstName;
        this.lastName = lastName;
    }
    
    
    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}
