package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name="Moter Test", group="Linear OpMode")

public class MotorTest  extends LinearOpMode{

    private DcMotor leftFrontDrive = null;
    private DcMotor leftBackDrive = null;
    private DcMotor rightFrontDrive = null;
    private DcMotor rightBackDrive = null;
     float fl;
    float bl;
    float fr;
    float br;
    float wheal;



    int mode;


  @Override
    public void runOpMode() {

    leftFrontDrive  = hardwareMap.get(DcMotor.class, "FrontLeft");
    leftBackDrive  = hardwareMap.get(DcMotor.class, "BackLeft");
    rightFrontDrive = hardwareMap.get(DcMotor.class, "FrontRight");
    rightBackDrive = hardwareMap.get(DcMotor.class, "BackRight");
    mode = 1;


      waitForStart();
        while (opModeIsActive()){
            if(gamepad1.y)
            {
                if(mode == 1){mode=2;}else {mode=1;}
            }

            if(mode==2)
              {
                 telemetry.addData("mode","drive");

                br = gamepad1.left_stick_y+gamepad1.left_stick_x+gamepad1.right_stick_x;
                bl = gamepad1.left_stick_y+gamepad1.left_stick_x-gamepad1.right_stick_x;
                fr = gamepad1.left_stick_y+gamepad1.left_stick_x+gamepad1.right_stick_x;
                fl = gamepad1.left_stick_y+gamepad1.left_stick_x-gamepad1.right_stick_x;

             }
            else if (mode == 1)
             {
                if (gamepad1.aWasPressed()){
                    if(wheal == 4)
                     {
                        wheal = 1;
                      }
                    else
                      {
                          wheal += 1;
                      }
                }

                telemetry.addData("mode","consecutive");
                 if(wheal==1)
                  {
                    telemetry.addData("wheal","FrontRight");
                    fr = 1;
                    fl = 0;
                    bl = 0;
                    br = 0 ;

                  }
                 else if (wheal==2)
                  {
                    telemetry.addData("wheal","BackRight");
                      fr = 0;
                      fl = 0;
                      bl = 0;
                      br = 1 ;
                  }
                 else if (wheal==3)
                  {
                    telemetry.addData("wheal","BackLeft");
                      fr = 0;
                      fl = 0;
                      bl = 1;
                      br = 0 ;
                  }
                 else if (wheal==4)
                  {    telemetry.addData("wheal","FrontLeft");
                      fr = 0;
                      fl = 1;
                      bl = 0;
                      br = 0 ;
                  }

            }
            telemetry.update();
            leftBackDrive.setPower(bl/2);
            leftFrontDrive.setPower(fl/2);
            rightBackDrive.setPower(br/2);
            rightFrontDrive.setPower(fr/2);


        }

  }

    }





