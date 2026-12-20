 /* Copyright (c) 2021 FIRST. All rights reserved.
  *
  * Redistribution and use in source and binary forms, with or without modification,
  * are permitted (subject to the limitations in the disclaimer below) provided that
  * the following conditions are met:
  *
  * Redistributions of source code must retain the above copyright notice, this list
  * of conditions and the following disclaimer.
  *
  * Redistributions in binary form must reproduce the above copyright notice, this
  * list of conditions and the following disclaimer in the documentation and/or
  * other materials provided with the distribution.
  *
  * Neither the name of FIRST nor the names of its contributors may be used to endorse or
  * promote products derived from this software without specific prior written permission.
  *
  * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
  * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
  * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
  * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
  * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
  * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
  * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
  * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
  * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
  * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
  * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
  */

 package org.firstinspires.ftc.teamcode;

 import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
 import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
 import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
 import com.qualcomm.robotcore.hardware.AnalogInput;
 import com.qualcomm.robotcore.hardware.DcMotor;
 import com.qualcomm.robotcore.hardware.DcMotorEx;
 import com.qualcomm.robotcore.hardware.DcMotorSimple;
 import com.qualcomm.robotcore.hardware.IMU;
 import com.qualcomm.robotcore.hardware.Servo;
 import com.qualcomm.robotcore.util.Range;

 import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

 import java.util.ArrayList;
 import java.util.Map;
 import java.util.Objects;
 import java.util.concurrent.atomic.AtomicInteger;


 @TeleOp(name="Field Centric Mecanum Teleop", group="Linear OpMode")

 public class BioBuzzTeleOp extends LinearOpMode {

     // Declare OpMode members for each of the 4 motors.

     private DcMotor leftFrontDrive = null;

     private Servo turretServo = null;
     private DcMotor leftBackDrive = null;
     private DcMotor rightFrontDrive = null;
     private DcMotor rightBackDrive = null;
    private DcMotorEx launcherMotor1 = null;
     private DcMotorEx launcherMotor2 = null;
    private Servo launcherServo = null;
    private Servo servoGate = null;
    private Servo flwServo = null;
     private DcMotor intake1 = null;
     private DcMotor intake2 = null;
     private DcMotorEx turret;
     //private AnalogInput servofeedback;
     private double x;
     private double y;
     private double sticktheta;
     private double stickmag;
     private double fieldtheta;
     private double fx;
     private double launchAngle;
     private double launchSpeed;
     private double Vy;
     private double Vx;
     private double Distance;

     private double increasing_value;
     private boolean team;
     //True is red, false is blue
     private double ofset;
     private double latest_camera_correction_x = 0.5;
     //for apriltag detection, is updated on runopmode()
     private double timepas;
     private boolean silent;









     @Override
     public void runOpMode() {



         IMU imu;
         HiveDetector9001 Limelight;
         // Retrieve the IMU from the hardware map
         imu = hardwareMap.get(IMU.class, "imu");
         Limelight = new HiveDetector9001(hardwareMap, "limelight");
         // Adjust the orientation parameters to match your robot
         IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                 RevHubOrientationOnRobot.LogoFacingDirection.FORWARD,
                 RevHubOrientationOnRobot.UsbFacingDirection.DOWN));
         // Without this, the REV Hub's orientation is assumed to be logo up / USB forward
         imu.initialize(parameters);






         // Initialize the hardware variables. Note that the strings used here must correspond
         // to the names assigned during the robot configuration step on the DS or RC devices.


         //make sure this works while wireing

         leftFrontDrive  = hardwareMap.get(DcMotor.class, "FrontLeft");
         leftBackDrive  = hardwareMap.get(DcMotor.class, "BackLeft");
         rightFrontDrive = hardwareMap.get(DcMotor.class, "FrontRight");
         rightBackDrive = hardwareMap.get(DcMotor.class, "BackRight");

         intake1 = hardwareMap.get(DcMotor.class,"intake_motor1");
         intake2 = hardwareMap.get(DcMotor.class,"intake_motor2");
         launcherMotor1 = hardwareMap.get(DcMotorEx.class,"launcher_motor1");
       //  launcherMotor2 = hardwareMap.get(DcMotorEx.class,"launcher_motor2");
         launcherServo = hardwareMap.get(Servo.class,"launcher_servo");
        // turret = hardwareMap.get(DcMotorEx.class,"turrit_motor");
         servoGate = hardwareMap.get(Servo.class,"servo_gate");
         flwServo = hardwareMap.get(Servo.class,"flower_intake");
         turretServo = hardwareMap.get(Servo.class, "turret_servo");


         leftFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
         leftBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
         rightFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
         rightBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
         leftBackDrive.setDirection(DcMotorSimple.Direction.REVERSE);
          //turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        team = true;

         AtomicInteger targetedTag = new AtomicInteger(); //This is not to be overwritten every loop unless the tag is not visible to the camera. Prevents robot from switching between tags while aiming at a tag cluster. Congidious


         //------------------------------------------------------------------------------------
       //  servofeedback = hardwareMap.get(AnalogInput.class, "positional_feedback");
         //(loop):
        // double turret_servo_pos = ((servofeedback.getVoltage() / 3) * 360);



         //-------------------------------------------------------------------------------------


        silent =true;
       ofset = turretServo.getPosition();

         waitForStart();

         if(gamepad1.yWasPressed()){
             if(silent)
             {
                 silent = false;
             }
             else
             {
                 silent = true;
             }

         }


         while (opModeIsActive()){
            if(!silent)
            {
                if (gamepad1.a) {
                    intake1.setPower(-1);
                    intake2.setPower(-1);
                } else {
                    intake1.setPower(1);
                    intake2.setPower(1);
                }
            }

            if(gamepad1.x)
            {
                imu.resetYaw();
            }

            if(gamepad1.right_trigger>0.5)
            {
                servoGate.setPosition(1);
            }
            else
            {
                servoGate.setPosition(0);
            }

            // Flower Servo
            if (gamepad1.left_bumper)
            {
                flwServo.setPosition(1);
            }
            else
            {
                flwServo.setPosition(0);
            }

             sticktheta = Math.atan2( -gamepad1.left_stick_y , -gamepad1.left_stick_x );
             stickmag = Math.hypot( -gamepad1.left_stick_x , -gamepad1.left_stick_y);
             fieldtheta = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS)+Math.PI/2;

             x = Math.sin(sticktheta+fieldtheta)*stickmag;
             y = Math.cos(sticktheta+fieldtheta)*stickmag;

             //increasing_value += 0.1;

             Map<Integer, AprilTag187> apriltagsdata = Limelight.GetLatestResults();

             double correction_speed = 0.01;

             ArrayList<Integer> apriltagids;

             //create int array of all apriltag keys
             int[] keys = apriltagsdata.keySet().stream()
                     .mapToInt(Integer::intValue)
                     .toArray();

             //will be set to true if a
             boolean targetTagVisible = false;

             for (int key : keys) {
                 telemetry.addData("", key);
                if (key == targetedTag.get()){
                    targetTagVisible = true;
                }
             }

             if (!targetTagVisible){
                 //make targetedTag able to be overwritten by setting it to zero (none)
                 targetedTag.set(0);
             }

             targetedTag.set(0);

             apriltagsdata.forEach((key, apriltag) -> {
                 double pitchtolerance = 45.0;
                 if ((apriltag.pose.getOrientation().getPitch() < pitchtolerance) && ((targetedTag.get() == apriltag.id) || (targetedTag.get() == 0))) {
                     if (Objects.equals(apriltag.getQuadrant(), "Red Audience") || Objects.equals(apriltag.getQuadrant(), "Red Scoring")) {
                         if (team) {
                             targetedTag.set(apriltag.id);
                             // TODO Probably too big
                             latest_camera_correction_x += apriltag.tx / 360;
                             telemetry.addData("TX: ", apriltag.tx);
                         }
                     } else if (Objects.equals(apriltag.getQuadrant(), "Blue Audience") || Objects.equals(apriltag.getQuadrant(), "Blue Scoring")) {
                         if (!team) {
                             targetedTag.set(apriltag.id);
                             latest_camera_correction_x +=  apriltag.tx / 360;
                             telemetry.addData("TX: ", apriltag.tx);
                         }
                     }
                 }
             });

             // TODO Put this back in... its the hunting
             if (targetedTag.get() == 0) {
                if((increasing_value-timepas)>5 ){
                     latest_camera_correction_x =  ofset;
                }
             }else {
                 timepas = increasing_value;
             }

             // TODO Fix limits so cords aren't ripped off.
             latest_camera_correction_x = Range.clip(latest_camera_correction_x, 0, 0.2);
             telemetry.addData("LatestCC", latest_camera_correction_x);
             turretServo.setPosition(latest_camera_correction_x);

//             stickmag = Math.hypot( -gamepad1.left_stick_x , -gamepad1.left_stick_y);
//             feldthata = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
;

             leftBackDrive.setPower(y -x + gamepad1.right_stick_x);
             rightBackDrive.setPower((y+ x - gamepad1.right_stick_x));
             leftFrontDrive.setPower(y+x +gamepad1.right_stick_x);
             rightFrontDrive.setPower(y -x -gamepad1.right_stick_x);

             //-------------------------------------------------------------------------------------
             //   turit code, sunny add your code here when your done (use right triger) |
             //                                                                         \|/
             //-----------------------------------------------------------------------------------

            Distance = 0.5;

           //  Math.atan(Vy/Vx);

             Vx = Math.pow(Distance,4)*(-0.123)+Math.pow(Distance,3)*(0.5)-Math.pow(Distance,2)*(0.978)+ Distance *(2.13)-0.004;

             Vy=(4.9*Math.pow(Distance /Vx,2)+1.1)/(Distance /Vx);

             launchAngle = Math.atan(Vy/Vx);

             launchSpeed = ((60*Math.sqrt(Math.pow(1.1,2)+Math.pow(Distance,2))/Math.PI*0.048)/6000)+0.53;

             launcherServo.setPosition(launchAngle);


             if(!silent){ launcherMotor1.setVelocity(2800*launchSpeed);}

            // launcherMotor2.setVelocity(2800*launchSpeed);

             telemetry.addData("Target: ", targetedTag);
             telemetry.addData("ofset",ofset);

             telemetry.update();


         }
     }}

