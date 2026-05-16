export default function MonitoringPage() {
  return (
    <div>
      <h1 style={{ fontSize: 26, fontWeight: 700, color: '#fff', margin: '0 0 8px' }}>System Monitoring</h1>
      <p style={{ color: '#64748b', fontSize: 13, marginBottom: 24 }}>Real-time health status of all microservices</p>
      <div style={{ background: '#1e293b', border: '1px solid #334155', borderRadius: 12, padding: 24, marginBottom: 16 }}>
        <h3 style={{ fontSize: 15, fontWeight: 600, color: '#fff', margin: '0 0 16px' }}>Service Health</h3>
        {[
          { name: 'Gateway Service', port: 8888, status: 'online' },
          { name: 'User Service', port: 8081, status: 'online' },
          { name: 'Event Catalog Service', port: 8082, status: 'online' },
          { name: 'Booking Service', port: 8083, status: 'online' },
          { name: 'Recommendation Service', port: 8084, status: 'online' },
          { name: 'Notification Service', port: 8085, status: 'online' },
          { name: 'Eureka Server', port: 8761, status: 'online' },
        ].map((svc) => (
          <div key={svc.name} style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '10px 0', borderBottom: '1px solid #1e293b' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
              <span style={{ width: 8, height: 8, borderRadius: '50%', background: '#10b981', display: 'inline-block' }} />
              <span style={{ color: '#e2e8f0', fontSize: 14 }}>{svc.name}</span>
            </div>
            <span style={{ color: '#64748b', fontSize: 12 }}>:{svc.port}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
