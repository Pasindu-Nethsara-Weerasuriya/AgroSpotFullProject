package lk.lifesystemsinc.agrospotadmin.manager;

import lk.lifesystemsinc.agrospotadmin.model.Admin;

public class UserManager {

    /// this singleton pattern used to get the user date when login

    private static UserManager instance;
    private Admin currentAdmin;

    private UserManager() {

        /// pirvate constructor

    }

    public static synchronized UserManager getInstance() {

        if (instance == null) {

            instance = new UserManager();

        }

        return instance;

    }

    public static void setInstance(UserManager instance) {
        UserManager.instance = instance;
    }

    public Admin getCurrentUser() {
        return currentAdmin;
    }

    public void setCurrentUser(Admin currentUser) {
        this.currentAdmin = currentUser;
    }

    public void clear() {

        currentAdmin = null;

    }

}
