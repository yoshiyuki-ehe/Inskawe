// Referensi 1 : https://www.youtube.com/watch?v=jqjzM85pcYM
// Referensi 2 : https://github.com/jamesalvarez/draggable-piechart/blob/master/example.js

/**
 * @author @esevel18
 */
const colors1 = ["#6050DC", "#D52DB7", "#FF2E7E", "#FF6B45", "#FFAB05"];
const colors2 = ["#C608D1", "#FF00FE", "#FF77FD", "#FFA9FD", "#2900A5"];

// console.log("\n===========LIKES==========\n", mostLiked);
// console.log("\n===========USED==========\n", mostUsed);

const totalLikes = mostLikedValues.reduce((sum, val) => sum + val, 0);
const totalUsed = mostUsedValues.reduce((sum, val) => sum + val, 0);

showPieChart(
    mostLikedLabels, 
    mostLikedValues, 
    document.getElementById("likes-pie-chart"), 
    totalLikes, 
    document.getElementById("most-liked"),
    colors1);

showPieChart(
    mostUsedLabels, 
    mostUsedValues, 
    document.getElementById("used-pie-chart"), 
    totalUsed, 
    document.getElementById("most-used"),
    colors2);

/**
 * 
 * @param {Array<String>} label 
 * @param {Array<Number>} values 
 * @param {HTMLCanvasElement} canvas
 * @param {Number} total
 * @param {HTMLElement} container
 * @param {Array<String>} colors
 */
function showPieChart(label, values, canvas, total, container, colors) {
    console.log("pie-chart on load");

    let startAngle = 0;

    // Value of pie chart in percent
    // https://developer.mozilla.org/en-US/docs/Web/API/CanvasRenderingContext2D/canvas
    const ctx = canvas.getContext("2d");

    // Middle point of canvas
    const centerX = canvas.width / 2;
    const centerY = canvas.height / 2;
    const radius = centerX;

    // Calculate angels

    values.forEach((value, index) => {
        // Angle = num / total * 360 degree -> 360 degree == 2*pi
        const angle = (value / total) * Math.PI * 2;

        const endAngle = startAngle + angle;

        // Tell Contex to prepare
        ctx.beginPath();

        // Move to the center of cavaas
        ctx.moveTo(centerX, centerY);

        // Draw the circle
        ctx.arc(centerX, centerY, radius, startAngle, endAngle);

        // Tell the contex that path is finished
        ctx.closePath();
    
        // Fill color 
        ctx.fillStyle = colors[index];
        ctx.fill();

        // Set the next start angle
        startAngle = endAngle;
    });

    const legendItems = container.querySelectorAll(`.legend-item`);
    console.log("\n=============\n", legendItems);
    createLegend(legendItems, values, total, colors);
}

/**
 * 
 * @param {Array<HTMLElement>} legendItems 
 * @param {Array<Number>} values 
 * @param {Number} total 
 * @param {Array<String} colors
 */
function createLegend(legendItems, values, total, colors){
    fillLegendColor(legendItems, colors);
    appendLegendPercentage(legendItems, values, total);
}

/**
 * 
 * @param {Array<HTMLElement>} legendItems 
 * @param {Array<String>} colors
 */
function fillLegendColor(legendItems, colors){
    legendItems.forEach((item, index) => {
        item.querySelector(".legend-color").style.backgroundColor = colors[index];
    });
}

/**
 * 
 * @param {Array<HTMLElement>} legendItems 
 * @param {Array<Number>} values
 * @param {Number} total
 */
function appendLegendPercentage(legendItems, values, total){
    legendItems.forEach((item, index) => {
        item.querySelector(".percentage").textContent = `${calculatePercentage(values[index], total).toFixed(2)} %`;
    });
}

/**
 * 
 * @param {Number} value 
 * @param {Number} total 
 * @returns Number
 */
function calculatePercentage(value, total){
    return (value / total) * 100;
}