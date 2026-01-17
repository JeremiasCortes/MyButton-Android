package com.jeremiascortes.jeremiasbutton;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;

public class JeremiasButton extends View {

    private Paint borderPaint;
    private Paint backgroundPaint;
    private Paint textPaint;

    private int neonColor = Color.CYAN;
    private float borderWidth = 12f;
    private float borderRadius = 30f;
    private int animationDuration = 1500;
    private String buttonText = "Jeremias";
    private float textSize = 50f;
    private int textColor = Color.WHITE;

    private float rotationAngle = 0f;
    private ValueAnimator animator;
    private final RectF rectF = new RectF();
    private final Matrix matrix = new Matrix();
    private SweepGradient sweepGradient;

    private float buttonScale = 1.0f; // Nueva variable para la escala
    private OnClickListener onClickListener; // Listener para el clic

    public JeremiasButton(Context context) {
        super(context);
        init(null);
    }

    public JeremiasButton(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }

    public JeremiasButton(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    private void init(@Nullable AttributeSet attrs) {
        if (attrs != null) {
            TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.JeremiasButton);
            neonColor = a.getColor(R.styleable.JeremiasButton_neonColor, neonColor);
            borderWidth = a.getDimension(R.styleable.JeremiasButton_borderWidth, borderWidth);
            borderRadius = a.getDimension(R.styleable.JeremiasButton_borderRadius, borderRadius);
            animationDuration = a.getInt(R.styleable.JeremiasButton_animationDuration, animationDuration);
            buttonText = a.getString(R.styleable.JeremiasButton_buttonText);
            if (buttonText == null) buttonText = "Jeremias";
            textSize = a.getDimension(R.styleable.JeremiasButton_android_textSize, textSize);
            textColor = a.getColor(R.styleable.JeremiasButton_android_textColor, textColor);
            a.recycle();
        }

        borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(borderWidth);

        backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundPaint.setColor(Color.parseColor("#1A1A1A")); // Slightly lighter dark for contrast
        backgroundPaint.setStyle(Paint.Style.FILL);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(textColor);
        textPaint.setTextSize(textSize);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        startAnimation();
    }

    private void startAnimation() {
        if (animator != null) {
            animator.cancel();
        }
        animator = ValueAnimator.ofFloat(0f, 360f);
        animator.setDuration(animationDuration);
        animator.setInterpolator(new LinearInterpolator());
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.addUpdateListener(animation -> {
            rotationAngle = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        rectF.set(borderWidth / 2, borderWidth / 2, w - borderWidth / 2, h - borderWidth / 2);

        // Neon effect colors: a sharp burst of color in a sea of transparency
        int[] colors = {
                Color.TRANSPARENT,
                neonColor,
                Color.TRANSPARENT,
                Color.TRANSPARENT
        };
        float[] positions = {0.0f, 0.25f, 0.5f, 1.0f};
        sweepGradient = new SweepGradient(w / 2f, h / 2f, colors, positions);
        borderPaint.setShader(sweepGradient);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.save(); // Guardar estado del canvas

        // Aplicar la escala (efecto de presionado)
        canvas.scale(buttonScale, buttonScale, getWidth() / 2f, getHeight() / 2f);

        // Draw background
        canvas.drawRoundRect(rectF, borderRadius, borderRadius, backgroundPaint);

        // Apply rotation to the gradient shader
        if (sweepGradient != null) {
            matrix.setRotate(rotationAngle, getWidth() / 2f, getHeight() / 2f);
            sweepGradient.setLocalMatrix(matrix);
        }

        // Draw the neon border
        canvas.drawRoundRect(rectF, borderRadius, borderRadius, borderPaint);

        // Draw centered text
        float xPos = getWidth() / 2f;
        float yPos = (getHeight() / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2);
        canvas.drawText(buttonText, xPos, yPos, textPaint);

        canvas.restore(); // Restaurar estado del canvas
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) {
            animator.cancel();
        }
    }

    public void setNeonColor(int color) {
        this.neonColor = color;
        onSizeChanged(getWidth(), getHeight(), getWidth(), getHeight());
        invalidate();
    }

    public void setButtonText(String text) {
        this.buttonText = text;
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                animateScale(0.9f); // Encoger al presionar
                return true;

            case MotionEvent.ACTION_UP:
                animateScale(1.0f); // Volver al tamaño normal
                if (onClickListener != null) {
                    onClickListener.onClick(this); // Ejecutar acción del click
                }
                return true;

            case MotionEvent.ACTION_CANCEL:
                animateScale(1.0f); // Restaurar si se cancela el toque
                return true;
        }
        return super.onTouchEvent(event);
    }

    // Animador de escala
    private void animateScale(float targetScale) {
        ValueAnimator scaleAnimator = ValueAnimator.ofFloat(buttonScale, targetScale);
        scaleAnimator.setDuration(100); // Rápido
        scaleAnimator.addUpdateListener(animation -> {
            buttonScale = (float) animation.getAnimatedValue();
            invalidate();
        });
        scaleAnimator.start();
    }

    @Override
    public void setOnClickListener(@Nullable OnClickListener l) {
        this.onClickListener = l;
    }
}
