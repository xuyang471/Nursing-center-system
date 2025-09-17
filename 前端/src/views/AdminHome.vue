<template>
  <div class="home-container">
    <!-- 统计卡片区域 -->
    <div class="stats-container dashboard-stats">
      <el-card class="stat-card dashboard-card card-blue">
        <div class="stat-content">
          <div class="stat-icon client-icon">
            <span class="stat-value-in-circle">{{ statsData.customerCount }}</span>
          </div>
          <div class="stat-info">
            <div class="stat-title">客户人数</div>
          </div>
        </div>
      </el-card>
      <el-card class="stat-card dashboard-card card-purple">
        <div class="stat-content">
          <div class="stat-icon nursing-icon">
            <span class="stat-value-in-circle">{{ statsData.nursingProjectCount }}</span>
          </div>
          <div class="stat-info">
            <div class="stat-title">护理项目</div>
          </div>
        </div>
      </el-card>
      <el-card class="stat-card dashboard-card card-green">
        <div class="stat-content">
          <div class="stat-icon caretaker-icon">
            <span class="stat-value-in-circle">{{ statsData.caretakerCount }}</span>
          </div>
          <div class="stat-info">
            <div class="stat-title">护工人数</div>
          </div>
        </div>
      </el-card>
      <el-card class="stat-card dashboard-card card-yellow">
        <div class="stat-content">
          <div class="stat-icon bed-icon">
            <span class="stat-value-in-circle">{{ statsData.bedCount }}</span>
          </div>
          <div class="stat-info">
            <div class="stat-title">床位总数</div>
          </div>
        </div>
      </el-card>
      <el-card class="stat-card dashboard-card card-red">
        <div class="stat-content">
          <div class="stat-icon dish-icon">
            <span class="stat-value-in-circle">{{ statsData.dishCount }}</span>
          </div>
          <div class="stat-info">
            <div class="stat-title">菜品总数</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 五图大屏布局 -->
    <div class="dashboard-five-charts">
      <div class="side-charts">
        <div class="side-chart-box pie-chart-box">
          <div ref="chartRef" class="chart-inner"></div>
        </div>
        <div class="side-chart-box caretaker-bar-chart-box">
          <div ref="chartRefCaretaker" class="chart-inner caretaker-bar-scroll"></div>
        </div>
      </div>
      <div class="main-chart-box">
        <div ref="chartRef2" class="main-chart-inner"></div>
      </div>
      <div class="side-charts">
        <div class="side-chart-box">
          <div ref="chartRefRadar" class="chart-inner"></div>
        </div>
        <div class="side-chart-box">
          <div ref="chartRefStayDuration" class="chart-inner"></div>
        </div>
      </div>
    </div>

    <div class="copyright-container">
      @Copyright 2025-2035 VS战队
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue';
import * as echarts from 'echarts';
import axios from 'axios';

// 定义响应式对象来存储统计数据
const statsData = ref({
  customerCount: 0,
  nursingProjectCount: 0,
  caretakerCount: 0,
  bedCount: 0,
  dishCount: 0
});
const chartRef = ref(null);
const chartRef2 = ref(null);
const chartRefRadar = ref(null);
const chartRefCaretaker = ref(null);
const chartRefStayDuration = ref(null);
const caretakerChartInstance = ref(null);
const caretakerResizeHandler = ref(null);
const stayDurationChartInstance = ref(null);

// 纯色条形图配色
const barColors = [
  '#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc'
];
// 使用用户提供的皇冠SVG
const crownSvg =
  'image://data:image/svg+xml;utf8,<svg t="1751460559659" class="icon" viewBox="0 0 1138 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" width="32" height="32"><path d="M186.997713 866.592817L96.433117 325.992722l245.184301 204.225439 224.932418-358.162496 200.641538 358.219383 275.334574-204.282326-83.965668 540.600095H186.997713zM60.821662 269.503625a59.902336 59.902336 0 1 1 0-119.747785 59.902336 59.902336 0 0 1 0 119.747785zM569.8493 119.776228A59.902336 59.902336 0 1 1 569.8493 0.028444a59.902336 59.902336 0 0 1 0 119.747784z m508.970751 149.727397a59.902336 59.902336 0 1 1 0-119.747785 59.902336 59.902336 0 0 1 0 119.747785zM213.279649 1001.984612a28.443654 28.443654 0 1 1 0-56.887309h720.193328a28.443654 28.443654 0 0 1 0 56.887309H213.222762z" fill="#BD983D"></path></svg>';

const crownPngUrl = '/crown.png'; // public 目录下的图片，确保已复制

// 护理级别占比饼图
const initNursingLevelPieChart = () => {
    axios.get('customer/pie')
        .then(response => {
            const nursingLevelData = response.data.nursingLevelCounts;

            const chartDom = chartRef.value;
            const myChart = echarts.init(chartDom);
            const option = {
                title: {
                    text: '护理级别占比',
                    left: 'center',
                    top: 5,
                    textStyle: {
                        fontSize: 16,
                        fontWeight: 'bold',
                    },
                },
                tooltip: {
                    trigger: 'item',
                },
                legend: {
                    orient: 'vertical',
                    right: 0,
                    top: 'middle',
                    itemWidth: 10,
                    itemHeight: 8,
                    textStyle: {
                        fontSize: 12,
                        color: '#666',
                    },
                    icon: 'circle',
                },
                series: [
                    {
                        name: '护理级别',
                        type: 'pie',
                        radius: ['50%', '68%'],
                        center: ['32%', '54%'], // 靠左
                        avoidLabelOverlap: false,
                        itemStyle: {
                            borderRadius: 10,
                            borderColor: '#fff',
                            borderWidth: 2,
                        },
                        label: {
                            show: false,
                            position: 'center',
                        },
                        emphasis: {
                            label: {
                                show: true,
                                fontSize: '14',
                                fontWeight: 'bold',
                            },
                        },
                        labelLine: {
                            show: false,
                        },
                        data: nursingLevelData,
                    },
                ],
            };
            myChart.setOption(option);

            window.addEventListener('resize', () => {
                myChart.resize();
            });

            onUnmounted(() => {
                window.removeEventListener('resize', () => {
                    myChart.resize();
                });
                myChart.dispose();
            });
        })
        .catch(error => {
            console.error('获取护理级别数据失败:', error);
        });
};

// 护理老人和自理老人统计折线图
const initElderlyLineChart = () => {
  axios.get('customer/tiao')
    .then(response => {
      const data = response.data;
      const chartDom = chartRef2.value;
      const myChart = echarts.init(chartDom);
      const option = {
        title: {
          text: '护理老人和自理老人统计',
          left: 'center',
          top: 10,
          textStyle: {
            fontSize: 18,
            fontWeight: 'bold',
          },
        },
        tooltip: {
          trigger: 'axis',
        },
        legend: {
          data: ['护理老人', '自理老人'],
          top: 48,
          left: 'center',
          itemWidth: 14,
          itemHeight: 10,
          borderRadius: 8,
          backgroundColor: 'rgba(245,247,255,0.7)',
          padding: [4, 12],
          textStyle: {
            fontSize: 13,
            color: '#333',
            fontWeight: 500,
          },
        },
        grid: {
          left: '3%',
          right: '4%',
          top: 90,
          bottom: '3%',
          containLabel: true,
        },
        xAxis: {
          type: 'category',
          data: data.months,
        },
        yAxis: {
          type: 'value',
        },
        series: [
          {
            name: '护理老人',
            type: 'line',
            data: data.careElderlyData,
            itemStyle: {
              color: '#5470c6',
            },
            smooth: true,
            symbol: 'circle',
            symbolSize: 8,
            lineStyle: {
              width: 3
            }
          },
          {
            name: '自理老人',
            type: 'line',
            data: data.selfElderlyData,
            itemStyle: {
              color: '#91cc75',
            },
            smooth: true,
            symbol: 'circle',
            symbolSize: 8,
            lineStyle: {
              width: 3
            }
          },
        ],
      };
      myChart.setOption(option);
      window.addEventListener('resize', () => {
        myChart.resize();
      });
      onUnmounted(() => {
        window.removeEventListener('resize', () => {
          myChart.resize();
        });
        myChart.dispose();
      });
    })
    .catch(error => {
      console.error('获取护理老人和自理老人数据失败:', error);
    });
};

// 客户年龄分布雷达图
const radarResizeHandler = ref(null);
const radarChartInstance = ref(null);
const initCustomerAgeRadarChart = () => {
  axios.get('customer/age-distribution')
    .then(response => {
      const data = response.data.data;
      console.log('ageRanges:', data.ageRanges);
      console.log('counts:', data.counts);
      if (!data.ageRanges || !data.counts || !Array.isArray(data.ageRanges) || !Array.isArray(data.counts) || data.ageRanges.length !== data.counts.length) return;
      nextTick(() => {
        const chartDom = chartRefRadar.value;
        if (!chartDom) return;
        // 销毁旧实例，防止重复初始化
        if (radarChartInstance.value) {
          radarChartInstance.value.dispose();
        }
        const myChart = echarts.init(chartDom);
        radarChartInstance.value = myChart;
        const maxVal = Math.max(...data.counts, 5) || 5;
        const option = {
          title: {
            text: '客户年龄分布',
            left: 'center',
            top: 1,
            textStyle: {
              fontSize: 15,
              fontWeight: 'bold',
            },
          },
          tooltip: {},
          radar: {
            indicator: data.ageRanges.map((name) => ({ name, max: maxVal })),
            radius: '60%',
            center: ['50%', '55%'],
            name: {
              textStyle: {
                color: '#333',
                fontWeight: 'bold'
              }
            }
          },
          series: [{
            name: '客户年龄分布',
            type: 'radar',
            data: [
              {
                value: data.counts,
                name: '客户数',
                areaStyle: { color: 'rgba(64,158,255,0.15)' },
                lineStyle: { color: '#409eff', width: 2 },
                symbol: 'circle',
                symbolSize: 6,
                itemStyle: { color: '#409eff' },
              },
            ],
          }],
        };
        myChart.setOption(option);
        // 先移除旧的 resize 事件
        if (radarResizeHandler.value) {
          window.removeEventListener('resize', radarResizeHandler.value);
        }
        radarResizeHandler.value = () => {
          myChart.resize();
        };
        window.addEventListener('resize', radarResizeHandler.value);
      });
    })
    .catch((err) => {
      console.error('雷达图数据获取失败', err);
    });
};

const initCaretakerCustomerChart = () => {
  axios.get('customer/caretaker-customer-counts')
    .then(response => {
      const data = response.data.data;
      if (!Array.isArray(data) || data.length === 0) return;
      // 找到最大值索引
      const maxCount = Math.max(...data.map(item => item.customerCount));
      const maxIndex = data.findIndex(item => item.customerCount === maxCount);
      nextTick(() => {
        const chartDom = chartRefCaretaker.value;
        if (!chartDom) return;
        if (caretakerChartInstance.value) {
          caretakerChartInstance.value.dispose();
        }
        const myChart = echarts.init(chartDom);
        // yAxis 只放名字，皇冠用formatter
        const yAxisData = data.map(item => item.caretakerName);
        const option = {
          title: {
            text: '各护工服务客户人数',
            left: 'center',
            top: 10,
            textStyle: { fontSize: 15, fontWeight: 'bold' }
          },
          tooltip: { trigger: 'axis' },
          grid: { left: 80, right: 60, top: 50, bottom: 30 },
          xAxis: {
            type: 'value',
            boundaryGap: [0, 0.01],
            minInterval: 1
          },
          yAxis: {
            type: 'category',
            data: yAxisData,
            axisLabel: {
              color: '#333',
              fontWeight: 'bold',
              formatter: function (value, idx) {
                if (idx === maxIndex) {
                  // 用富文本+span加动画class
                  return '{crown|} ' + value;
                }
                return value;
              },
              rich: {
                crown: {
                  height: 22,
                  width: 22,
                  align: 'center',
                  backgroundColor: {
                    image: crownPngUrl
                  },
                  // 让ECharts渲染时带上动画class
                  // 但ECharts不支持直接加class，只能用CSS hack
                }
              }
            }
          },
          series: [{
            type: 'bar',
            data: data.map((item, idx) => ({
              value: item.customerCount,
              itemStyle: {
                color: barColors[idx % barColors.length]
              },
              label: {
                show: true,
                position: 'right',
                color: idx === maxIndex ? '#d4af37' : '#222',
                fontWeight: idx === maxIndex ? 'bolder' : 'bold',
                fontSize: 16,
                formatter: (params) => params.value
              }
            })),
            barWidth: 22,
            z: 3,
            animationEasing: 'elasticOut',
            animationDelay: (idx) => idx * 80
          }]
        };
        myChart.setOption(option);
        // 让ECharts渲染后给皇冠图片加动画class
        setTimeout(() => {
          const crowns = chartDom.querySelectorAll('tspan[style*="background"]');
          crowns.forEach(c => {
            const parent = c.parentNode;
            if (parent && !parent.classList.contains('echarts-crown-anim')) {
              parent.classList.add('echarts-crown-anim');
            }
          });
        }, 300);
        if (caretakerResizeHandler.value) {
          window.removeEventListener('resize', caretakerResizeHandler.value);
        }
        caretakerResizeHandler.value = () => { myChart.resize(); };
        window.addEventListener('resize', caretakerResizeHandler.value);
      });
    });
};

const initStayDurationChart = () => {
  axios.get('customer/stay-duration-distribution')
    .then(response => {
      const data = response.data.data;
      if (!data.stayRanges || !data.counts) return;
      nextTick(() => {
        const chartDom = chartRefStayDuration.value;
        if (!chartDom) return;
        if (stayDurationChartInstance.value) {
          stayDurationChartInstance.value.dispose();
        }
        const myChart = echarts.init(chartDom);
        stayDurationChartInstance.value = myChart;
        const option = {
          title: {
            text: '客户入住时长分布',
            left: 'center',
            top: 10,
            textStyle: { fontSize: 15, fontWeight: 'bold' }
          },
          tooltip: { trigger: 'axis' },
          xAxis: {
            type: 'category',
            data: data.stayRanges,
            axisLabel: { fontWeight: 'bold' }
          },
          yAxis: {
            type: 'value',
            minInterval: 1
          },
          series: [{
            type: 'bar',
            data: data.counts,
            barWidth: 32,
            itemStyle: {
              color: '#73c0de'
            }
          }]
        };
        myChart.setOption(option);
        window.addEventListener('resize', () => myChart.resize());
      });
    });
};

const fetchStats = () => {
  axios.get('customer/count')
    .then(response => {
      statsData.value = response.data;
    });
};

// 页面加载时初始化图表和统计数据
onMounted(() => {
  initNursingLevelPieChart();
  initElderlyLineChart();
  fetchStats();
  initCustomerAgeRadarChart();
  initCaretakerCustomerChart();
  initStayDurationChart();
});

onUnmounted(() => {
  if (radarResizeHandler.value) {
    window.removeEventListener('resize', radarResizeHandler.value);
  }
  if (radarChartInstance.value) {
    radarChartInstance.value.dispose();
  }
  if (caretakerResizeHandler.value) {
    window.removeEventListener('resize', caretakerResizeHandler.value);
  }
  if (caretakerChartInstance.value) {
    caretakerChartInstance.value.dispose();
  }
  if (stayDurationChartInstance.value) {
    stayDurationChartInstance.value.dispose();
  }
});
</script>

<style scoped>
/* 数据大屏风格美化 */
.home-container {
  height: 82vh;
}

.dashboard-stats {
  display: flex;
  justify-content: space-between;
  margin-bottom: 30px;
  gap: 30px;
}

.dashboard-card {
  width: 18%;
  border-radius: 18px;
  box-shadow: 0 6px 32px 0 rgba(64, 158, 255, 0.10), 0 1.5px 6px 0 rgba(0,0,0,0.04);
  height: 130px;
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #eaf4ff 60%, #fafdff 100%);
  border: none;
  transition: transform 0.2s;
}
.dashboard-card:hover {
  transform: translateY(-6px) scale(1.03);
  box-shadow: 0 12px 40px 0 rgba(64, 158, 255, 0.18), 0 2px 8px 0 rgba(0,0,0,0.06);
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  background: none;
  border-width: 4px;
  border-style: dashed;
  border-color: rgba(64,158,255,0.45);
  color: inherit;
  font-size: 0;
  border-image: none;
  border-radius: 50%;
  border-style: dashed;
  border-width: 4px;
  border-opacity: 0.5;
  border-spacing: 2px;
  background-clip: padding-box;
  background-origin: border-box;
}
.client-icon {
  border-color: rgba(64,158,255,0.45);
}
.nursing-icon {
  border-color: rgba(84,112,198,0.45);
}
.caretaker-icon {
  border-color: rgba(145,204,117,0.45);
}
.bed-icon {
  border-color: rgba(250,200,88,0.45);
}
.dish-icon {
  border-color: rgba(238,102,102,0.45);
}

.stat-info {
  display: flex;
  flex-direction: column;
}
.stat-title {
  font-size: 16px;
  color: #666;
  margin-bottom: 6px;
  letter-spacing: 1px;
}
.stat-value-in-circle {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  font-size: 2rem;
  font-weight: bold;
  color: #222;
  letter-spacing: 2px;
}

/* 五图大屏布局样式 */
.dashboard-five-charts {
  display: flex;
  justify-content: center;
  align-items: stretch;
  gap: 24px;
  margin-top: 32px;
  height: 55vh;
}
.side-charts {
  display: flex;
  flex-direction: column;
  gap: 24px;
  flex: 1 1 0;
  min-width: 0;
}
.side-chart-box {
  background: #fff;
  border-radius: 18px;
  box-shadow: 0 4px 18px rgba(64,158,255,0.08);
  display: flex;
  align-items: center;
  justify-content: center;
  height: 220px;
  padding: 0px 0px 0px 0px;
  min-height: 220px;
  box-shadow: 0 6px 24px rgba(64,158,255,0.10);
  border-radius: 22px;
  display: flex;
  align-items: center;
  justify-content: flex-start;
}
.pie-chart-box {
  padding: 0px 0px 0px 0px;
  min-height: 220px;
  box-shadow: 0 6px 24px rgba(64,158,255,0.10);
  border-radius: 22px;
  display: flex;
  align-items: center;
  justify-content: flex-start;
}
.main-chart-box {
  flex: 2 1 0;
  min-width: 0;
  background: #fff;
  border-radius: 22px;
  box-shadow: 0 6px 24px rgba(64,158,255,0.10);
  display: flex;
  align-items: center;
  justify-content: center;
  height: 420px;
  padding: 0 18px;
}
.main-chart-inner {
  width: 100%;
  height: 98%;
}
.chart-inner {
  width: 100%;
  height: 98%;
}
.dashboard-placeholder {
  background: repeating-linear-gradient(135deg, #f3f6fd, #f8fafc 20px);
  border: 2px dashed #b0b8d1;
  color: #b0b8d1;
  font-size: 16px;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.copyright-container {
  text-align: center;
  font-size: 15px;
  color: #999;
  border-top: 1px solid #eee;
  padding-top: 18px;
  margin-top: 20px;
}

/* 卡片背景色多样化 */
.card-blue {
  background: linear-gradient(135deg, #eaf4ff 60%, #fafdff 100%); /* 浅蓝 */
}
.card-purple {
  background: linear-gradient(135deg, #f0f1ff 60%, #fafdff 100%); /* 浅紫 */
}
.card-green {
  background: linear-gradient(135deg, #f0fff4 60%, #fafdff 100%); /* 浅绿 */
}
.card-yellow {
  background: linear-gradient(135deg, #fffbe9 60%, #fafdff 100%); /* 浅黄 */
}
.card-red {
  background: linear-gradient(135deg, #fff0f0 60%, #fafdff 100%); /* 浅红 */
}

.caretaker-bar-chart-box { height: 220px; overflow-y: auto; }
.caretaker-bar-scroll { min-height: 220px; max-height: 220px; }

@keyframes crown-bounce {
  0%, 100% {
    transform: translateY(0);
  }
  20% {
    transform: translateY(-8px);
  }
  40% {
    transform: translateY(-4px);
  }
  60% {
    transform: translateY(-8px);
  }
  80% {
    transform: translateY(-4px);
  }
}

.echarts-crown-anim {
  animation: crown-bounce 1.2s infinite;
  display: inline-block;
  vertical-align: middle;
}
</style>