package lk.lifesystemsinc.agrospotfarmer.codesGenerator;

import java.security.SecureRandom;

public class verificationCodegenerator {

    public static String generateCode () {

        SecureRandom secureRandom = new SecureRandom(); ///secure random object

        int fourDigitNumber = secureRandom.nextInt(10000); ///get the value between 0 - 10000

        return String.format("#AGS"+"%04d", fourDigitNumber);

    }

}
