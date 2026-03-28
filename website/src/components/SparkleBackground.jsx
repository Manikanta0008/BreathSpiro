import React, { useEffect, useRef } from 'react';

const SparkleBackground = () => {
    const canvasRef = useRef(null);

    useEffect(() => {
        const canvas = canvasRef.current;
        if (!canvas) return;

        const ctx = canvas.getContext('2d');
        let animationFrameId;

        // Set canvas dimensions
        const setCanvasSize = () => {
            canvas.width = window.innerWidth;
            canvas.height = window.innerHeight;
        };
        setCanvasSize();
        window.addEventListener('resize', setCanvasSize);

        // Particle Configuration
        const particlesArray = [];
        const maxParticles = 80;
        // Cool, calm medical tech colors
        const colors = ['#38bdf8', '#34d399', '#818cf8', '#a7f3d0'];

        // Mouse tracking
        const mouse = {
            x: null,
            y: null,
            radius: 120
        };

        const handleMouseMove = (event) => {
            mouse.x = event.clientX;
            mouse.y = event.clientY;
        };

        const handleMouseOut = () => {
            mouse.x = null;
            mouse.y = null;
        };

        window.addEventListener('mousemove', handleMouseMove);
        window.addEventListener('mouseout', handleMouseOut);

        class Particle {
            constructor() {
                this.x = Math.random() * canvas.width;
                this.y = Math.random() * canvas.height;
                this.size = Math.random() * 4 + 2;
                this.color = colors[Math.floor(Math.random() * colors.length)];
                this.opacity = Math.random() * 0.3 + 0.3;

                // Slow float up
                this.speedY = Math.random() * 0.4 + 0.1;
                // Subtle drift
                this.speedX = (Math.random() - 0.5) * 0.3;

                this.angle = Math.random() * 360;
                this.spin = (Math.random() < 0.5 ? -1 : 1) * (Math.random() * 0.008 + 0.002);
            }

            draw() {
                ctx.beginPath();
                ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2);
                ctx.fillStyle = this.color;
                ctx.globalAlpha = this.opacity;

                // Soft glow
                ctx.shadowBlur = 10;
                ctx.shadowColor = this.color;

                ctx.fill();

                ctx.globalAlpha = 1.0;
                ctx.shadowBlur = 0;
            }

            update() {
                this.y -= this.speedY;
                this.x += this.speedX + Math.sin(this.angle) * 0.1;
                this.angle += this.spin;

                if (this.y < -10) {
                    this.y = canvas.height + 10;
                    this.x = Math.random() * canvas.width;
                }
                if (this.x < -10) this.x = canvas.width + 10;
                if (this.x > canvas.width + 10) this.x = -10;

                // Cursor attraction / follow
                if (mouse.x != null && mouse.y != null) {
                    let dx = mouse.x - this.x;
                    let dy = mouse.y - this.y;
                    let distance = Math.sqrt(dx * dx + dy * dy);

                    if (distance < mouse.radius) {
                        const forceDirectionX = dx / distance;
                        const forceDirectionY = dy / distance;
                        const force = (mouse.radius - distance) / mouse.radius;

                        const swirlX = -forceDirectionY;
                        const swirlY = forceDirectionX;

                        this.x += (forceDirectionX * force * 1.5) + (swirlX * force * 0.8);
                        this.y += (forceDirectionY * force * 1.5) + (swirlY * force * 0.8);
                    }
                }

                this.draw();
            }
        }

        const init = () => {
            particlesArray.length = 0;
            for (let i = 0; i < maxParticles; i++) {
                particlesArray.push(new Particle());
            }
        };
        init();

        const animate = () => {
            ctx.clearRect(0, 0, canvas.width, canvas.height);
            for (let i = 0; i < particlesArray.length; i++) {
                particlesArray[i].update();
            }
            animationFrameId = requestAnimationFrame(animate);
        };
        animate();

        return () => {
            window.removeEventListener('resize', setCanvasSize);
            window.removeEventListener('mousemove', handleMouseMove);
            window.removeEventListener('mouseout', handleMouseOut);
            cancelAnimationFrame(animationFrameId);
        };
    }, []);

    return (
        <canvas
            ref={canvasRef}
            className="fixed inset-0 w-full h-full -z-10 pointer-events-none bg-slate-900"
            aria-hidden="true"
        />
    );
};

export default SparkleBackground;
