package com.college.controllers;


import com.college.*;
import com.college.utils.DbUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

import static com.college.utils.Errors.*;


@RestController
public class GeneralController {//קונטרולר->מחלקה שמאזינה לבקשות
    private List<User> allUsers = new ArrayList<>();//כל הרשימה הזאת הולכת לפח כשמאתחלים את השרת...
    //אז נרצה קונסיסטנסי, לשמור את המידע הזה בקובץ

    @Autowired//אנוטציה מוכרת של דיבייוטילס
    private DbUtils dbUtils;

    @PostConstruct
    public void init () {
    }

    @RequestMapping("/all")//בבקשה מחזירה איזשהו ג'ייסון
    public BasicResponse getAllUsers () {
        return new AllUsersResponse(
                true,
                null,
                dbUtils.getAllUsers());
    }

    //אפליקציית פוסטמן- מיועדת על מנת לשלוח בקשות API, יותר נוחה מאשר להקליד נתונים בתוך הURL בדפדפן
    //היום נעסוק באיך להעביר את המידע שיש לנו לזיכרון שהוא לא נדיף (אם נאתחל את השרת כל פעם, המידע שלנו נעלם ואנחנו לא נרצה את זה)

    @RequestMapping("create-user")
    public BasicResponse addUser (String first, String last, String phone) {
        if (first != null && !first.isEmpty()) {//רק אם יש בפנים איזשהו תוכן, ואנחנו נוסיף אותה בכל מקרה בצד שרת כי אני לא מכיר את הקליינט, אני לא יודעת איזה הגנות הם יעשו/או לא יעשו ולכן אני אעדיף תמיד לעשות הגנה כפולה (לא נסמוך על הקליינט)
            if (last != null && !last.isEmpty()) {
                User user = new User(first, last, phone, "");//הוא עשה פה מחרוזת ריקה כדי שלא תהיה שגיאה (אנחנו לא הגדרנו בכלל שם משתמש)
                 dbUtils.createUserOnDb(user);//פה הוא פונה למחלקה הזאת ויוצר את היוזר הזה בדטה בייס
                return new BasicResponse(true, null);
            } else {
                return new BasicResponse(false, ERROR_MISSING_LAST_NAME);
            }
        } else {
            return new BasicResponse(false, ERROR_MISSING_FIRST_NAME);
        }
    }

    @RequestMapping("is-username-available")
    public BasicResponse isUsernameAvailable (String username) {
        if(username!=null&& !username.isEmpty()) {
            boolean available= dbUtils.isUsernameAvailable(username);
            //ועכשיו כל מה שנשאר זה להגיש את זה לקליינט
            //יצרנו מחלקה חדשה בשם בוליאןרספונס
            return new BooleanResponse(true,null,available);//לא יודעת למה לא עשה שגיאה אצל שי, בגלל שירשנו מתוך הבייסיק רספונס היינו צריכים להגדיר בבנאי של המחלקה החדשה שיקבל 3 פרמטרים ולא 1! כתבתי גם הערות במחלקה של הבן

        }else{
            return new BasicResponse(false, ERROR_MISSING_USERNAME);//יחזיר קוד שגיאה מתאים (לא היה לנו קוד שגיאה של שם משתמש אז הוספנו אותו במחלקה)
        }
    }
    //ניצור מתודה שמבצעת רישום sign-in
    @RequestMapping("sign-in")
    public BasicResponse signIn (String username,String phone) {//אמור לקבל סיסמה, אבל מלכתחילה לא יצרנו שדה כזה (נתקן שבוע הבא)
        if(username!=null&& !username.isEmpty()) {
            if(phone!=null && !phone.isEmpty()) {//גם פה אנחנו בודקים עבור סיסמה! נשנה בהמשך}
                User user= dbUtils.getUser(username,phone);
                return new UserResponse(user,null,true);//שי כתב הפוך את מה שהוא מקבל, אצלי המחלקה מקבלת קודם כל את היוזר, ואז את הפרמטרים ממחלקת האב
            }
        }else{
            return new BasicResponse(false, ERROR_MISSING_PASSWORD);//יחזיר קוד שגיאה מתאים (לא היה לנו קוד שגיאה של שם משתמש אז הוספנו אותו במחלקה)
        }
    }




}
